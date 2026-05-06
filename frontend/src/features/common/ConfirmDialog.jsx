import React from 'react';
import { useTranslation } from 'react-i18next';

export default function ConfirmDialog({ visible, onCancel, onConfirm }) {
  const { t } = useTranslation();

  if (!visible) {
    return null;
  }

  return (
    <div className="confirm-overlay visible" onClick={onCancel}>
      <div className="confirm-sheet" onClick={(e) => e.stopPropagation()}>
        <div className="confirm-title">{t('deleteChatTitle')}</div>
        <div className="confirm-sub">{t('deleteChatSub')}</div>
        <div className="confirm-actions">
          <button className="confirm-cancel" onClick={onCancel} type="button">
            {t('cancel')}
          </button>
          <button className="confirm-delete" onClick={onConfirm} type="button">
            {t('delete')}
          </button>
        </div>
      </div>
    </div>
  );
}
