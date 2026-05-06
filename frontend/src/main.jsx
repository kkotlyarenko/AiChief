import React from 'react';
import { createRoot } from 'react-dom/client';
import { I18nextProvider } from 'react-i18next';
import App from './app/App';
import i18n from './i18n/i18n';
import { prepareTelegramMiniApp } from './lib/telegram';
import './app/styles.css';

prepareTelegramMiniApp();

createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <I18nextProvider i18n={i18n}>
      <App />
    </I18nextProvider>
  </React.StrictMode>,
);
