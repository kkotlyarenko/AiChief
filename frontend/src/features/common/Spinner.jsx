import React from 'react';

export default function Spinner({ visible }) {
  if (!visible) {
    return null;
  }

  return (
    <div className="spinner-overlay visible">
      <div className="spinner" />
    </div>
  );
}
