import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import ChatListView from '../features/chat/ChatListView';
import ChatView from '../features/chat/ChatView';
import ConfirmDialog from '../features/common/ConfirmDialog';
import Spinner from '../features/common/Spinner';
import Toast from '../features/common/Toast';
import {
  authUser,
  createChat,
  deleteChat,
  getChatById,
  getChatList,
  getMe,
  sendMessage,
} from '../lib/api';
import { clearToken, getToken, setToken } from '../lib/storage';
import {
  applyTelegramTheme,
  getTelegramDisplayName,
  getTelegramInitData,
  getTelegramUser,
  subscribeToTelegramThemeChanges,
} from '../lib/telegram';

function normalizeMessages(messages) {
  return [...(messages || [])].reverse();
}

export default function App() {
  const { t, i18n } = useTranslation();
  const [token, setAuthToken] = useState(getToken());
  const [telegramUser] = useState(() => getTelegramUser());
  const [user, setUser] = useState(null);
  const [view, setView] = useState('list');
  const [exitingView, setExitingView] = useState(null);
  const [chats, setChats] = useState([]);
  const [activeChat, setActiveChat] = useState(null);
  const [messages, setMessages] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isSending, setIsSending] = useState(false);
  const [toast, setToast] = useState('');
  const [startupError, setStartupError] = useState('');
  const [deleteTargetId, setDeleteTargetId] = useState(null);
  const bootstrapAttempted = useRef(false);
  const telegramLoginAttempted = useRef(false);
  const viewTransitionTimeoutRef = useRef(null);
  const displayUser = user
    ? {
        ...telegramUser,
        ...user,
        photoUrl: user.photoUrl || telegramUser?.photoUrl || '',
      }
    : telegramUser;

  // Helper to animate view transition
  function transitionToView(newView) {
    if (view === newView) {
      return;
    }

    setExitingView(view);
    if (viewTransitionTimeoutRef.current) {
      clearTimeout(viewTransitionTimeoutRef.current);
    }
    viewTransitionTimeoutRef.current = setTimeout(() => {
      setView(newView);
      setExitingView(null);
    }, 280);
  }

  // Cleanup timeout on unmount
  useEffect(() => {
    return () => {
      if (viewTransitionTimeoutRef.current) {
        clearTimeout(viewTransitionTimeoutRef.current);
      }
    };
  }, []);

  useEffect(() => {
    applyTelegramTheme();
    return subscribeToTelegramThemeChanges(applyTelegramTheme);
  }, []);

  useEffect(() => {
    if (token) {
      initSession(token);
      return;
    }

    if (bootstrapAttempted.current) {
      return;
    }

    bootstrapAttempted.current = true;

    const initData = getTelegramInitData();
    if (!initData) {
      setStartupError(t('telegramInitDataMissing'));
      setLoading(false);
      return;
    }

    handleAuth({ initData });
  }, [token]);

  useEffect(() => {
    if (!toast) {
      return;
    }

    const timer = setTimeout(() => setToast(''), 2800);
    return () => clearTimeout(timer);
  }, [toast]);

  useEffect(() => {
    if (!token) {
      return;
    }

    let cancelled = false;

    const tick = async () => {
      try {
        await refreshChatList(token);
      } catch (error) {
        if (!cancelled && error?.code === 401) {
          handleUnauthorized();
        }
      }
    };

    tick();
    const interval = setInterval(tick, 5000);

    return () => {
      cancelled = true;
      clearInterval(interval);
    };
  }, [token]);

  useEffect(() => {
    if (!token || view !== 'chat' || !activeChat?.id || isSending) {
      return;
    }

    let cancelled = false;

    const tick = async () => {
      try {
        await refreshActiveChat(token, activeChat.id);
      } catch (error) {
        if (!cancelled && error?.code === 401) {
          handleUnauthorized();
        }
      }
    };

    tick();
    const interval = setInterval(tick, 5000);

    return () => {
      cancelled = true;
      clearInterval(interval);
    };
  }, [token, view, activeChat?.id, isSending]);

  useEffect(() => {
    if (token || !telegramUser || telegramLoginAttempted.current) {
      return;
    }

    const initData = getTelegramInitData();
    if (!initData) {
      return;
    }

    telegramLoginAttempted.current = true;
    handleAuth({ initData });
  }, [telegramUser, token]);

  async function initSession(currentToken) {
    setLoading(true);
    try {
      const me = await getMe(currentToken);
      setUser(me);
      await refreshChatList(currentToken);
      setView('list');
      setStartupError('');
    } catch {
      handleUnauthorized();
      setToast(t('sessionExpired'));
    } finally {
      setLoading(false);
    }
  }

  async function refreshChatList(currentToken = token) {
    if (!currentToken) {
      return;
    }
    const data = await getChatList(currentToken);
    setChats(data.chats || []);
  }

  async function refreshActiveChat(currentToken = token, chatId = activeChat?.id) {
    if (!currentToken || !chatId) {
      return;
    }

    const data = await getChatById(currentToken, chatId);
    setMessages(normalizeMessages(data.messages));
  }

  function handleUnauthorized() {
    clearToken();
    setAuthToken(null);
    setUser(null);
    setChats([]);
    setMessages([]);
    setActiveChat(null);
    setView('list');
    setStartupError('');
    bootstrapAttempted.current = false;
    telegramLoginAttempted.current = false;
  }

  async function handleAuth(credentials) {
    setLoading(true);
    try {
      const data = await authUser(credentials);
      setToken(data.jwt);
      setAuthToken(data.jwt);
      setStartupError('');
      setView('list');
    } finally {
      setLoading(false);
    }
  }

  function handleLogout() {
    handleUnauthorized();
  }

  async function handleCreateChat() {
    if (!token) {
      return;
    }

    setLoading(true);
    try {
      const chat = await createChat(token);
      await refreshChatList();
      await openChat({ id: chat.id, name: chat.name || t('newChatTitle') });
    } catch (error) {
      if (error.code === 401) {
        handleUnauthorized();
      } else {
        setToast(t('createChatFailed'));
      }
    } finally {
      setLoading(false);
    }
  }

  async function openChat(chat) {
    if (!token) {
      return;
    }

    setLoading(true);
    try {
      const data = await getChatById(token, chat.id);
      setMessages(normalizeMessages(data.messages));
      setActiveChat(chat);
      transitionToView('chat');
    } catch (error) {
      if (error.code === 401) {
        handleUnauthorized();
      } else {
        setToast(t('loadChatFailed'));
      }
    } finally {
      setLoading(false);
    }
  }

  async function handleConfirmDelete() {
    if (!token || !deleteTargetId) {
      return;
    }

    const targetId = deleteTargetId;
    setDeleteTargetId(null);
    setLoading(true);
    try {
      await deleteChat(token, targetId);
      await refreshChatList();
      setToast(t('chatDeleted'));
      if (activeChat?.id === targetId) {
        setActiveChat(null);
        setMessages([]);
        transitionToView('list');
      }
    } catch (error) {
      if (error.code === 401) {
        handleUnauthorized();
      } else {
        setToast(t('deleteFailed'));
      }
    } finally {
      setLoading(false);
    }
  }

  async function handleSendMessage({ text, imageFile, previewUrl, onCleanup }) {
    if (!token || !activeChat) {
      return;
    }

    const optimisticMessage = {
      role: 'USER',
      text: text || null,
      imageUrl: previewUrl || null,
      creationDate: Date.now(),
    };

    setMessages((prev) => [...prev, optimisticMessage]);
    setIsSending(true);

    try {
      const data = await sendMessage({
        token,
        chatId: activeChat.id,
        text,
        imageFile,
      });

      // Add AI response message
      if (data?.agentMessage) {
        setMessages((prev) => [...prev, data.agentMessage]);
      }

      // Update chat name if backend provided it (especially important for first response)
      if (data?.chatName && activeChat.name !== data.chatName) {
        setActiveChat((prev) => ({ ...prev, name: data.chatName }));
      }

      await refreshChatList();
    } catch (error) {
      if (error.code === 401) {
        handleUnauthorized();
      } else {
        setToast(t('sendFailed'));
      }
    } finally {
      setIsSending(false);
      // Clean up preview URL only after response received
      if (onCleanup) {
        onCleanup();
      }
    }
  }

  return (
    <>
      {token ? (
        <div id="app" className="visible">
          <div
            id="chat-list-view"
            className={`view ${view === 'list' ? 'active' : ''} ${exitingView === 'list' ? 'exiting' : ''}`}
          >
            <ChatListView
              chats={chats}
              user={displayUser}
              locale={i18n.language}
              onCreateChat={handleCreateChat}
              onOpenChat={openChat}
              onDeleteChat={setDeleteTargetId}
            />
          </div>

          <div
            id="chat-view"
            className={`view ${view === 'chat' ? 'active' : ''} ${exitingView === 'chat' ? 'exiting' : ''}`}
          >
            {activeChat ? (
              <ChatView
                chatName={activeChat?.name}
                messages={messages}
                locale={i18n.language}
                isSending={isSending}
                onBack={async () => {
                  transitionToView('list');
                  setActiveChat(null);
                  await refreshChatList();
                }}
                onSend={handleSendMessage}
              />
            ) : null}
          </div>
        </div>
      ) : null}

      {startupError ? <div className="startup-error">{startupError}</div> : null}

      <Spinner visible={loading} />
      <Toast message={toast} />
      <ConfirmDialog
        visible={Boolean(deleteTargetId)}
        onCancel={() => setDeleteTargetId(null)}
        onConfirm={handleConfirmDelete}
      />
    </>
  );
}
