import React, { useEffect, useState } from 'react';
import { socialApi } from '../../api';
import './ModalCompartir.css';


export default function ModalCompartir({ receta, onClose }) {
  const [links,   setLinks]   = useState(null);
  const [loading, setLoading] = useState(true);
  const [copiado, setCopiado] = useState(false);

  useEffect(() => {
    // Obtener links del servidor
    socialApi.getLinks(receta.id, receta.nombre)
      .then(setLinks)
      .catch(() => setLinks(null))
      .finally(() => setLoading(false));

    // Cerrar con Escape
    const handler = (e) => { if (e.key === 'Escape') onClose(); };
    window.addEventListener('keydown', handler);
    return () => window.removeEventListener('keydown', handler);
  }, [receta.id, receta.nombre, onClose]);

  const compartirEn = async (redSocial, url) => {
    // Abrir la URL en nueva pestaña
    window.open(url, '_blank', 'noopener,noreferrer');
    // Registrar el compartido en el backend (no bloquea si falla)
    try {
      await socialApi.registrar(receta.id, receta.nombre, redSocial);
    } catch { /* silencioso */ }
  };

  const copiarUrl = async () => {
    if (!links?.urlDirecta) return;
    try {
      await navigator.clipboard.writeText(links.urlDirecta);
      setCopiado(true);
      setTimeout(() => setCopiado(false), 2500);
      await socialApi.registrar(receta.id, receta.nombre, 'copiar').catch(() => {});
    } catch {
      // Fallback para navegadores sin Clipboard API
      alert(`Copia esta URL: ${links.urlDirecta}`);
    }
  };

  // Definición de los botones de redes sociales
  const redes = links ? [
    {
      id:    'whatsapp',
      label: 'WhatsApp',
      icon:  '💬',
      url:   links.whatsapp,
      color: '#25D366',
    },
    {
      id:    'facebook',
      label: 'Facebook',
      icon:  '📘',
      url:   links.facebook,
      color: '#1877F2',
    },
    {
      id:    'twitter',
      label: 'X / Twitter',
      icon:  '🐦',
      url:   links.twitter,
      color: '#1DA1F2',
    },
    {
      id:    'instagram',
      label: 'Instagram',
      icon:  '📷',
      url:   links.instagram, // URL directa (Instagram no tiene API de compartir web)
      color: '#E4405F',
    },
  ] : [];

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div
        className="modal-compartir animate-fade-up"
        onClick={e => e.stopPropagation()} // evitar cerrar al hacer clic dentro
        role="dialog"
        aria-modal="true"
        aria-label="Compartir receta"
      >
        {/* Cabecera */}
        <div className="modal-header">
          <h2>📤 Compartir receta</h2>
          <button className="modal-close" onClick={onClose} aria-label="Cerrar">✕</button>
        </div>

        {/* Nombre de la receta */}
        <div className="modal-receta-nombre">
          <img
            src={receta.imagen}
            alt={receta.nombre}
            className="modal-receta-img"
            onError={e => { e.target.style.display = 'none'; }}
          />
          <div>
            <p className="modal-receta-label">Compartiendo</p>
            <strong>{receta.nombre}</strong>
          </div>
        </div>

        {/* Botones de redes */}
        {loading ? (
          <div className="loading-center" style={{ padding: '2rem' }}>
            <div className="spinner" />
          </div>
        ) : (
          <>
            <div className="modal-redes">
              {redes.map(red => (
                <button
                  key={red.id}
                  className="red-btn"
                  style={{ '--red-color': red.color }}
                  onClick={() => compartirEn(red.id, red.url)}
                >
                  <span className="red-icon">{red.icon}</span>
                  <span>{red.label}</span>
                </button>
              ))}
            </div>

            {/* Copiar URL */}
            <div className="modal-url-row">
              <input
                type="text"
                className="input modal-url-input"
                value={links?.urlDirecta || ''}
                readOnly
              />
              <button
                className={`btn ${copiado ? 'btn-primary' : 'btn-outline'}`}
                onClick={copiarUrl}
              >
                {copiado ? '✅ Copiado' : '📋 Copiar'}
              </button>
            </div>

            {links?.totalCompartidos > 0 && (
              <p className="modal-stats">
                Esta receta ha sido compartida <strong>{links.totalCompartidos}</strong> veces.
              </p>
            )}
          </>
        )}
      </div>
    </div>
  );
}
