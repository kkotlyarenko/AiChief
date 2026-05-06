import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { formatTime } from '../../lib/date';

const loadedImageCache = new Set();

function getStableMessageKey(message) {
  if (message?.id !== undefined && message?.id !== null) {
    return `id:${String(message.id)}`;
  }

  return `msg:${message?.role || ''}:${message?.creationDate || ''}:${message?.text || ''}:${message?.imageUrl ? 'img' : 'noimg'}`;
}

async function normalizeImageFile(file) {
  if (!file) {
    return null;
  }

  const type = file.type || '';
  const hasImageType = type.startsWith('image/');
  const shouldConvert = !hasImageType || /image\/(heic|heif)/i.test(type);

  if (!shouldConvert) {
    return file;
  }

  let objectUrl = '';

  try {
    objectUrl = URL.createObjectURL(file);

    const image = await new Promise((resolve, reject) => {
      const img = new Image();
      img.onload = () => resolve(img);
      img.onerror = reject;
      img.src = objectUrl;
    });

    const canvas = document.createElement('canvas');
    const width = image.naturalWidth || image.width || 1080;
    const height = image.naturalHeight || image.height || 1080;
    canvas.width = width;
    canvas.height = height;

    const context = canvas.getContext('2d');
    if (!context) {
      return file;
    }

    context.drawImage(image, 0, 0, width, height);

    const jpegBlob = await new Promise((resolve, reject) => {
      canvas.toBlob((blob) => {
        if (!blob) {
          reject(new Error('Failed to convert image blob'));
          return;
        }
        resolve(blob);
      }, 'image/jpeg', 0.92);
    });

    return new File([jpegBlob], `capture-${Date.now()}.jpg`, {
      type: 'image/jpeg',
      lastModified: Date.now(),
    });
  } catch {
    return file;
  } finally {
    if (objectUrl) {
      URL.revokeObjectURL(objectUrl);
    }
  }
}

function MessageMedia({ src, alt, compact = false, loading = 'lazy', fetchPriority = 'low' }) {
  const [loaded, setLoaded] = useState(() => loadedImageCache.has(src));

  useEffect(() => {
    setLoaded(loadedImageCache.has(src));
  }, [src]);

  function handleLoaded() {
    loadedImageCache.add(src);
    setLoaded(true);
  }

  return (
    <div className={`msg-media ${compact ? 'compact' : ''} ${loaded ? 'loaded' : 'loading'}`}>
      {!loaded ? (
        <div className="msg-media-skeleton" aria-hidden="true">
          <div className="msg-media-worm">
            <span className="msg-media-worm-seg" />
            <span className="msg-media-worm-seg" />
            <span className="msg-media-worm-seg" />
          </div>
        </div>
      ) : null}
      <img
        className="msg-image"
        src={src}
        alt={alt}
        loading={loading}
        fetchPriority={fetchPriority}
        decoding="async"
        onLoad={handleLoaded}
        onError={handleLoaded}
      />
    </div>
  );
}

function MessageItem({ message, locale, onOpenImage, imageLoading, imageFetchPriority }) {
  const isUser = message.role === 'USER';

  return (
    <div className={`msg ${isUser ? 'user' : 'agent'}`}>
      {message.imageUrl ? (
        <button className="msg-media-button" onClick={() => onOpenImage(message.imageUrl)} type="button">
          <MessageMedia
            src={message.imageUrl}
            alt="uploaded"
            loading={imageLoading}
            fetchPriority={imageFetchPriority}
          />
        </button>
      ) : null}
      {message.text ? <div className="msg-bubble">{message.text}</div> : null}
      {message.creationDate ? <div className="msg-time">{formatTime(message.creationDate, locale)}</div> : null}
    </div>
  );
}

export default function ChatView({
  chatName,
  messages,
  locale,
  isSending,
  onBack,
  onSend,
}) {
  const { t } = useTranslation();
  const [text, setText] = useState('');
  const [imageFile, setImageFile] = useState(null);
  const [previewUrl, setPreviewUrl] = useState('');
  const [viewerImage, setViewerImage] = useState('');
  const [isInputFocused, setIsInputFocused] = useState(false);
  const textRef = useRef(null);
  const fileInputRef = useRef(null);
  const scrollRef = useRef(null);
  const frozenImageByMessageKeyRef = useRef(new Map());

  const resolvedMessages = useMemo(() => {
    const knownKeys = new Set();

    const prepared = messages.map((message) => {
      const stableKey = getStableMessageKey(message);
      knownKeys.add(stableKey);

      if (message.imageUrl) {
        const existingUrl = frozenImageByMessageKeyRef.current.get(stableKey);
        if (!existingUrl) {
          frozenImageByMessageKeyRef.current.set(stableKey, message.imageUrl);
        }
      }

      return {
        ...message,
        _stableKey: stableKey,
        imageUrl: message.imageUrl ? frozenImageByMessageKeyRef.current.get(stableKey) || message.imageUrl : message.imageUrl,
      };
    });

    // Keep cache bounded to currently visible messages.
    for (const cachedKey of frozenImageByMessageKeyRef.current.keys()) {
      if (!knownKeys.has(cachedKey)) {
        frozenImageByMessageKeyRef.current.delete(cachedKey);
      }
    }

    return prepared;
  }, [messages]);

  useEffect(() => {
    if (!textRef.current) {
      return;
    }
    textRef.current.style.height = 'auto';
    textRef.current.style.height = `${Math.min(textRef.current.scrollHeight, 120)}px`;
  }, [text]);

  useEffect(() => {
    if (!scrollRef.current) {
      return;
    }
    scrollRef.current.scrollTop = scrollRef.current.scrollHeight;
  }, [messages, isSending]);

  useEffect(() => {
    if (!isInputFocused || !scrollRef.current) {
      return undefined;
    }

    const scrollToLatest = () => {
      if (!scrollRef.current) {
        return;
      }

      scrollRef.current.scrollTop = scrollRef.current.scrollHeight;
    };

    // Ensure chat snaps to latest message immediately when keyboard starts opening.
    const immediate = requestAnimationFrame(scrollToLatest);

    if (!window.visualViewport) {
      return () => cancelAnimationFrame(immediate);
    }

    const onViewportResize = () => {
      requestAnimationFrame(scrollToLatest);
    };

    window.visualViewport.addEventListener('resize', onViewportResize);
    window.visualViewport.addEventListener('scroll', onViewportResize);

    return () => {
      cancelAnimationFrame(immediate);
      window.visualViewport?.removeEventListener('resize', onViewportResize);
      window.visualViewport?.removeEventListener('scroll', onViewportResize);
    };
  }, [isInputFocused]);

  const canSend = useMemo(() => {
    return !isSending && (text.trim().length > 0 || imageFile);
  }, [isSending, text, imageFile]);

  function removeImage() {
    if (previewUrl) {
      URL.revokeObjectURL(previewUrl);
    }
    setImageFile(null);
    setPreviewUrl('');
  }

  async function handleSelectFile(e) {
    const file = e.target.files?.[0];
    if (!file) {
      return;
    }

    const normalizedFile = await normalizeImageFile(file);

    if (previewUrl) {
      URL.revokeObjectURL(previewUrl);
    }

    setImageFile(normalizedFile);
    const objectUrl = URL.createObjectURL(normalizedFile);
    setPreviewUrl(objectUrl);
    e.target.value = '';
  }

  useEffect(() => {
    return () => {
      if (previewUrl) {
        URL.revokeObjectURL(previewUrl);
      }
    };
  }, [previewUrl]);

  async function handleSend() {
    if (!canSend) {
      return;
    }

    const currentPreviewUrl = previewUrl;

    const payload = {
      text: text.trim(),
      imageFile,
      previewUrl,
      // Callback to clean up preview URL after backend response
      onCleanup: () => {
        if (currentPreviewUrl) {
          URL.revokeObjectURL(currentPreviewUrl);
        }
        setImageFile(null);
        setPreviewUrl('');
      },
    };

    // Clear input immediately for UX
    setText('');

    // Don't clear image yet - keep it displayed until response received
    // onCleanup callback will handle cleanup after backend responds
    await onSend(payload);
  }

  function onInputKeyDown(e) {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  }

  function openImageViewer(src) {
    setViewerImage(src);
  }

  function closeImageViewer() {
    setViewerImage('');
  }

  useEffect(() => {
    if (!viewerImage) {
      return undefined;
    }

    function handleKeyDown(event) {
      if (event.key === 'Escape') {
        closeImageViewer();
      }
    }

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [viewerImage]);

  return (
    <div className="view active" id="chat-view">
      <div className="chat-header">
        <button className="back-btn" onClick={onBack} type="button">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round">
            <polyline points="15 18 9 12 15 6" />
          </svg>
        </button>
        <div className="chat-header-info">
          <div className="chat-header-name">{chatName || t('noTitle')}</div>
        </div>
      </div>

      <div className="messages-scroll" ref={scrollRef}>
        {resolvedMessages.map((message, index) => {
          const distanceFromBottom = resolvedMessages.length - 1 - index;
          const imageLoading = distanceFromBottom <= 5 ? 'eager' : 'lazy';
          const imageFetchPriority = distanceFromBottom <= 2 ? 'high' : distanceFromBottom <= 8 ? 'auto' : 'low';

          return (
            <MessageItem
              key={message._stableKey}
              message={message}
              locale={locale}
              onOpenImage={openImageViewer}
              imageLoading={imageLoading}
              imageFetchPriority={imageFetchPriority}
            />
          );
        })}

        {isSending ? (
          <div className="msg agent" id="typing-msg">
            <div className="typing-indicator">
              <div className="typing-dot" />
              <div className="typing-dot" />
              <div className="typing-dot" />
            </div>
          </div>
        ) : null}
      </div>

      {viewerImage ? (
        <div className="image-viewer-overlay" onClick={closeImageViewer} role="presentation">
          <button className="image-viewer-close" onClick={closeImageViewer} type="button">
            ✕
          </button>
          <img
            className="image-viewer-image"
            src={viewerImage}
            alt="fullscreen preview"
            onClick={(event) => event.stopPropagation()}
          />
        </div>
      ) : null}

      <div className="input-bar">
        <div className={`image-preview-row ${previewUrl ? 'visible' : ''}`}>
          {previewUrl ? (
            <div className="image-preview-shell">
              <MessageMedia src={previewUrl} alt="preview" compact />
              <button className="remove-preview" onClick={removeImage} type="button">
                ✕
              </button>
            </div>
          ) : null}
        </div>
        <div className="input-row">
          <button className="attach-btn" onClick={() => fileInputRef.current?.click()} type="button">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <rect x="3" y="3" width="18" height="18" rx="3" />
              <circle cx="8.5" cy="8.5" r="1.5" />
              <polyline points="21 15 16 10 5 21" />
            </svg>
          </button>
          <input
            type="file"
            ref={fileInputRef}
            accept="image/*"
            style={{ display: 'none' }}
            onChange={handleSelectFile}
          />
          <textarea
            ref={textRef}
            className="msg-input"
            rows="1"
            placeholder={t('messagePlaceholder')}
            value={text}
            onChange={(e) => setText(e.target.value)}
            onKeyDown={onInputKeyDown}
            onFocus={() => setIsInputFocused(true)}
            onBlur={() => setIsInputFocused(false)}
          />
          <button className="send-btn" onClick={handleSend} disabled={!canSend} type="button">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round">
              <line x1="22" y1="2" x2="11" y2="13" />
              <polygon points="22 2 15 22 11 13 2 9 22 2" />
            </svg>
          </button>
        </div>
      </div>
    </div>
  );
}
