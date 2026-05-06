import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import { resources } from './translations';
import { getTelegramLocale } from '../lib/telegram';

const SUPPORTED_LANGUAGES = ['ru', 'en'];

function normalizeLanguage(value) {
  if (!value) {
    return null;
  }

  const normalized = value.toLowerCase().split(/[-_]/)[0];
  return SUPPORTED_LANGUAGES.includes(normalized) ? normalized : null;
}

const savedLanguage = localStorage.getItem('locale');
const telegramLanguage = getTelegramLocale();
const browserLanguage = navigator.language;
const language =
  normalizeLanguage(savedLanguage) ||
  telegramLanguage ||
  normalizeLanguage(browserLanguage) ||
  'en';

i18n.use(initReactI18next).init({
  resources,
  lng: language,
  fallbackLng: 'en',
  interpolation: {
    escapeValue: false,
  },
});

i18n.on('languageChanged', (lng) => {
  localStorage.setItem('locale', lng);
});

export default i18n;
