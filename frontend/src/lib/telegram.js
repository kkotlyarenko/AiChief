const SUPPORTED_LANGUAGES = ['ru', 'en'];

const FALLBACK_THEMES = {
  dark: {
    bg: '#0e0e0f',
    surface: '#181819',
    surface2: '#222224',
    surface3: '#2c2c2f',
    border: 'rgba(255, 255, 255, 0.07)',
    accent: '#f2f2f2',
    accentOn: '#111111',
    danger: '#e07070',
    text: '#f0ede8',
    textMuted: '#8a8880',
    textFaint: '#4a4a4d',
  },
  light: {
    bg: '#f5f5f5',
    surface: '#ffffff',
    surface2: '#f0f0f0',
    surface3: '#e3e3e3',
    border: 'rgba(15, 23, 42, 0.08)',
    accent: '#111111',
    accentOn: '#ffffff',
    danger: '#7a7a7a',
    text: '#111111',
    textMuted: '#545454',
    textFaint: 'rgba(17, 17, 17, 0.44)',
  },
};

function normalizeLanguage(value) {
  if (!value) {
    return null;
  }

  const normalized = value.toLowerCase().split(/[-_]/)[0];
  return SUPPORTED_LANGUAGES.includes(normalized) ? normalized : null;
}

function getTelegramWebApp() {
  if (typeof window === 'undefined') {
    return null;
  }

  return window.Telegram?.WebApp ?? null;
}

export function getTelegramInitData() {
  return getTelegramWebApp()?.initData || '';
}

function getInitDataFromUrl() {
  if (typeof window === 'undefined') {
    return '';
  }

  const searchParams = new URLSearchParams(window.location.search);
  const hash = window.location.hash.startsWith('#') ? window.location.hash.slice(1) : window.location.hash;
  const hashParams = new URLSearchParams(hash);

  return searchParams.get('tgWebAppData') || hashParams.get('tgWebAppData') || '';
}

function setCssInsetVariables(prefix, inset) {
  if (typeof document === 'undefined') {
    return;
  }

  const root = document.documentElement;
  const top = Number(inset?.top || 0);
  const bottom = Number(inset?.bottom || 0);
  const left = Number(inset?.left || 0);
  const right = Number(inset?.right || 0);

  root.style.setProperty(`--${prefix}-top`, `${top}px`);
  root.style.setProperty(`--${prefix}-bottom`, `${bottom}px`);
  root.style.setProperty(`--${prefix}-left`, `${left}px`);
  root.style.setProperty(`--${prefix}-right`, `${right}px`);
}

export function syncTelegramInsets() {
  const telegram = getTelegramWebApp();
  if (!telegram) {
    return false;
  }

  setCssInsetVariables('tg-safe-area-inset', telegram.safeAreaInset);
  setCssInsetVariables('tg-content-safe-area-inset', telegram.contentSafeAreaInset);

  return true;
}

function toRgb(hex) {
  if (!hex || typeof hex !== 'string') {
    return null;
  }

  const cleaned = hex.trim().replace('#', '');
  if (!/^[0-9a-f]{6}$/i.test(cleaned)) {
    return null;
  }

  const value = Number.parseInt(cleaned, 16);
  return {
    r: (value >> 16) & 255,
    g: (value >> 8) & 255,
    b: value & 255,
  };
}

function rgbaFromHex(hex, alpha) {
  const rgb = toRgb(hex);
  if (!rgb) {
    return null;
  }

  return `rgba(${rgb.r}, ${rgb.g}, ${rgb.b}, ${alpha})`;
}

function buildThemeVariables() {
  const telegram = getTelegramWebApp();
  const prefersLight =
    typeof window !== 'undefined' &&
    window.matchMedia?.('(prefers-color-scheme: light)')?.matches;
  const colorScheme = telegram?.colorScheme === 'light' || (!telegram && prefersLight) ? 'light' : 'dark';
  const themeParams = telegram?.themeParams || {};
  const fallback = FALLBACK_THEMES[colorScheme];
  const accent = fallback.accent;

  return {
    '--bg': themeParams.bg_color || fallback.bg,
    '--surface': themeParams.secondary_bg_color || fallback.surface,
    '--surface2': themeParams.secondary_bg_color || fallback.surface2,
    '--surface3': themeParams.header_bg_color || fallback.surface3,
    '--border': colorScheme === 'light' ? 'rgba(15, 23, 42, 0.08)' : 'rgba(255, 255, 255, 0.07)',
    '--accent': accent,
    '--accent-on': themeParams.button_text_color || fallback.accentOn,
    '--accent-dim': rgbaFromHex(accent, 0.14) || 'rgba(17, 17, 17, 0.12)',
    '--accent-glow': rgbaFromHex(accent, 0.24) || 'rgba(17, 17, 17, 0.22)',
    '--danger': themeParams.destructive_text_color || fallback.danger,
    '--text': themeParams.text_color || fallback.text,
    '--text-muted': themeParams.hint_color || fallback.textMuted,
    '--text-faint': fallback.textFaint,
    colorScheme,
  };
}

export function applyTelegramTheme() {
  if (typeof document === 'undefined') {
    return false;
  }

  syncTelegramInsets();

  const theme = buildThemeVariables();
  const root = document.documentElement;

  for (const [key, value] of Object.entries(theme)) {
    if (key === 'colorScheme') {
      root.dataset.theme = value;
      root.style.colorScheme = value;
      continue;
    }

    root.style.setProperty(key, value);
  }

  return Boolean(getTelegramWebApp());
}

export function prepareTelegramMiniApp() {
  const telegram = getTelegramWebApp();

  if (!telegram) {
    const fallbackInitData = getInitDataFromUrl();
    console.warn('[Telegram] WebApp SDK is unavailable. Open this page inside Telegram Mini App host.');
    applyTelegramTheme();
    return false;
  }

  telegram.ready?.();
  telegram.expand?.();

  syncTelegramInsets();

  const theme = buildThemeVariables();
  if (theme['--bg']) {
    telegram.setBackgroundColor?.(theme['--bg']);
  }

  if (theme['--surface']) {
    telegram.setHeaderColor?.(theme['--surface']);
    telegram.setBottomBarColor?.(theme['--surface']);
  }

  applyTelegramTheme();

  return true;
}

export function subscribeToTelegramThemeChanges(onChange) {
  const telegram = getTelegramWebApp();
  if (!telegram?.onEvent || !telegram?.offEvent) {
    return () => {};
  }

  const handler = () => {
    onChange();
  };

  telegram.onEvent('themeChanged', handler);
  telegram.onEvent('safeAreaChanged', handler);
  telegram.onEvent('contentSafeAreaChanged', handler);
  telegram.onEvent('viewportChanged', handler);

  return () => {
    telegram.offEvent('themeChanged', handler);
    telegram.offEvent('safeAreaChanged', handler);
    telegram.offEvent('contentSafeAreaChanged', handler);
    telegram.offEvent('viewportChanged', handler);
  };
}

export function getTelegramUser() {
  const telegram = getTelegramWebApp();
  const user = telegram?.initDataUnsafe?.user;

  if (!user) {
    return null;
  }

  return {
    id: user.id,
    username: user.username || '',
    firstName: user.first_name || '',
    lastName: user.last_name || '',
    photoUrl: user.photo_url || '',
    languageCode: user.language_code || '',
    isPremium: Boolean(user.is_premium),
  };
}

export function getTelegramLocale() {
  return normalizeLanguage(getTelegramUser()?.languageCode);
}

export function getTelegramDisplayName(user) {
  if (!user) {
    return '';
  }

  const fullName = [user.firstName, user.lastName].filter(Boolean).join(' ').trim();
  return user.username || fullName || `TG ${user.id}`;
}

export function getTelegramAvatarLabel(user) {
  if (!user) {
    return 'Telegram user';
  }

  return getTelegramDisplayName(user);
}
