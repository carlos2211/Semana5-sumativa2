import React, { useState } from 'react';
import './StarRating.css';


export default function StarRating({ value = 0, onChange, readonly = false, size = 'md' }) {
  const [hovered, setHovered] = useState(0);

  const active = hovered || value;

  if (readonly) {
    return (
      <div className={`star-rating readonly size-${size}`} aria-label={`${value} de 5 estrellas`}>
        {[1,2,3,4,5].map(n => (
          <span key={n} className={`star-icon ${n <= value ? 'filled' : ''}`}>★</span>
        ))}
      </div>
    );
  }

  return (
    <div
      className={`star-rating interactive size-${size}`}
      onMouseLeave={() => setHovered(0)}
      role="radiogroup"
      aria-label="Valoración"
    >
      {[1,2,3,4,5].map(n => (
        <button
          key={n}
          type="button"
          className={`star-btn ${n <= active ? 'filled' : ''}`}
          onMouseEnter={() => setHovered(n)}
          onClick={() => onChange && onChange(n)}
          aria-label={`${n} estrella${n > 1 ? 's' : ''}`}
        >
          ★
        </button>
      ))}
      <span className="star-label">
        {active > 0
          ? ['', 'Malo', 'Regular', 'Bueno', 'Muy bueno', 'Excelente'][active]
          : 'Selecciona'}
      </span>
    </div>
  );
}
