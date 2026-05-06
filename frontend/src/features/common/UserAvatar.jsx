import React from 'react';

function getFallbackText(fallbackText, label) {
  if (fallbackText) {
    return fallbackText;
  }

  if (label) {
    return label;
  }

  return 'U';
}

function getInitials(value) {
  if (!value) {
    return 'U';
  }

  const parts = value
    .split(/\s+/)
    .map((part) => part.trim())
    .filter(Boolean);

  if (parts.length === 0) {
    return value.slice(0, 2).toUpperCase();
  }

  if (parts.length === 1) {
    return parts[0].slice(0, 2).toUpperCase();
  }

  return `${parts[0][0]}${parts[1][0]}`.toUpperCase();
}

export default function UserAvatar({ className = '', imageUrl, label, fallbackText }) {
  const resolvedFallback = getFallbackText(fallbackText, label);
  const initials = getInitials(resolvedFallback);

  return (
    <div className={`${className} ${imageUrl ? 'has-image' : ''}`.trim()}>
      {imageUrl ? (
        <img className="avatar-image" src={imageUrl} alt={label || 'avatar'} />
      ) : (
        <span className="avatar-fallback">{initials}</span>
      )}
    </div>
  );
}