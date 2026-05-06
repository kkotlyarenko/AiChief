export function formatTime(ts, locale) {
  const value = Number.isNaN(Number(ts)) ? ts : Number(ts);
  return new Date(value).toLocaleTimeString(locale === 'ru' ? 'ru-RU' : 'en-US', {
    hour: '2-digit',
    minute: '2-digit',
  });
}
