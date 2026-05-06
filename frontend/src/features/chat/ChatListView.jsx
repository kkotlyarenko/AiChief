import React from 'react';
import { useTranslation } from 'react-i18next';
import { formatTime } from '../../lib/date';
import LocaleSwitcher from '../common/LocaleSwitcher';
import UserAvatar from '../common/UserAvatar';
import { getTelegramDisplayName } from '../../lib/telegram';

export default function ChatListView({
  chats,
  user,
  onCreateChat,
  onOpenChat,
  onDeleteChat,
  locale,
}) {
  const { t } = useTranslation();

  return (
    <div className="view active" id="list-view">
      <div className="list-header">
        <div className="list-title">{t('appName')}</div>
        <div className="list-actions">
          <LocaleSwitcher />
          <button className="new-chat-btn" onClick={onCreateChat} title={t('newChatTitle')} type="button">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M12 5v14M5 12h14" />
            </svg>
          </button>
        </div>
      </div>

      <div className="chat-list-scroll">
        {chats.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon">🍽️</div>
            <div className="empty-title">{t('noChats')}</div>
            <div className="empty-sub">{t('noChatsSubtitle')}</div>
          </div>
        ) : (
          chats.map((chat) => (
            <div className="chat-item" onClick={() => onOpenChat(chat)} key={chat.id}>
              <div className="chat-item-avatar">🍴</div>
              <div className="chat-item-info">
                <div className="chat-item-name">{chat.name || t('noTitle')}</div>
                <div className="chat-item-time">
                  {chat.lastMessageTime ? formatTime(chat.lastMessageTime, locale) : ''}
                </div>
              </div>
              <button
                className="chat-item-delete"
                onClick={(e) => {
                  e.stopPropagation();
                  onDeleteChat(chat.id);
                }}
                type="button"
              >
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <polyline points="3 6 5 6 21 6" />
                  <path d="M19 6l-1 14H6L5 6" />
                  <path d="M10 11v6" />
                  <path d="M14 11v6" />
                  <path d="M9 6V4h6v2" />
                </svg>
              </button>
            </div>
          ))
        )}
      </div>

      {user ? (
        <div className="user-footer">
          <UserAvatar
            className="user-avatar"
            imageUrl={user.photoUrl}
            label={getTelegramDisplayName(user)}
            fallbackText={getTelegramDisplayName(user)}
          />
          <div className="user-info">
            <div className="user-name">{getTelegramDisplayName(user)}</div>
            <div className="user-id">{t('userIdLabel', { id: user.id })}</div>
          </div>
        </div>
      ) : null}
    </div>
  );
}
