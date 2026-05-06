import React from 'react';
import { useTranslation } from 'react-i18next';

export default function LocaleSwitcher() {
  const { i18n, t } = useTranslation();

  return (
    <div className="locale-switcher" role="group" aria-label="Locale selector">
      <button
        type="button"
        className={`locale-btn ${i18n.language === 'ru' ? 'active' : ''}`}
        onClick={() => i18n.changeLanguage('ru')}
      >
        {t('localeRu')}
      </button>
      <button
        type="button"
        className={`locale-btn ${i18n.language === 'en' ? 'active' : ''}`}
        onClick={() => i18n.changeLanguage('en')}
      >
        {t('localeEn')}
      </button>
    </div>
  );
}
