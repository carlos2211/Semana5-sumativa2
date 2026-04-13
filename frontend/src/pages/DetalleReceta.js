import React, { useEffect, useState, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { recetasApi, mediaApi, comentariosApi, socialApi } from '../api';
import StarRating from '../components/ui/StarRating';
import ModalCompartir from '../components/ui/ModalCompartir';
import './DetalleReceta.css';


export default function DetalleReceta() {
  const { id }       = useParams();
  const { user }     = useAuth();
  const navigate     = useNavigate();

  // ── Estado ────────────────────────────────────────────────
  const [receta,       setReceta]       = useState(null);
  const [media,        setMedia]        = useState([]);
  const [comentarios,  setComentarios]  = useState([]);
  const [resumen,      setResumen]      = useState({ promedio: 0, totalComentarios: 0 });
  const [loading,      setLoading]      = useState(true);
  const [error,        setError]        = useState(null);

  // Media upload
  const [subiendo,     setSubiendo]     = useState(false);
  const [uploadError,  setUploadError]  = useState('');
  const [mediaSelec,   setMediaSelec]   = useState(null); // archivo seleccionado para preview

  // Nuevo comentario
  const [nuevoTexto,   setNuevoTexto]   = useState('');
  const [nuevaVal,     setNuevaVal]     = useState(0);
  const [enviando,     setEnviando]     = useState(false);
  const [comentError,  setComentError]  = useState('');

  // Modal de compartir
  const [modalCompartir, setModalCompartir] = useState(false);

  // ── Carga inicial ─────────────────────────────────────────
  const cargarDatos = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      const [rec, medFiles, comts, res] = await Promise.all([
        recetasApi.getPorId(id),
        mediaApi.listarPorReceta(id),
        comentariosApi.listarPorReceta(id),
        comentariosApi.getResumen(id),
      ]);
      setReceta(rec);
      setMedia(medFiles);
      setComentarios(comts);
      setResumen(res);
    } catch (e) {
      if (e.response?.status === 404) setError('Receta no encontrada.');
      else setError('Error al cargar la receta.');
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => { cargarDatos(); }, [cargarDatos]);

  // ── Subir archivo multimedia ──────────────────────────────
  const handleSubirMedia = async () => {
    if (!mediaSelec) return;
    try {
      setSubiendo(true);
      setUploadError('');
      const nuevo = await mediaApi.subirArchivo(id, mediaSelec);
      setMedia(prev => [...prev, nuevo]);
      setMediaSelec(null);
      // Limpiar input file
      document.getElementById('file-input').value = '';
    } catch (e) {
      setUploadError(e.response?.data?.error || 'Error al subir el archivo.');
    } finally {
      setSubiendo(false);
    }
  };

  const handleEliminarMedia = async (mediaId) => {
    if (!window.confirm('¿Eliminar este archivo?')) return;
    try {
      await mediaApi.eliminar(mediaId);
      setMedia(prev => prev.filter(m => m.id !== mediaId));
    } catch {
      alert('No se pudo eliminar el archivo.');
    }
  };

  // ── Enviar comentario ─────────────────────────────────────
  const handleComentario = async (e) => {
    e.preventDefault();
    setComentError('');
    if (!nuevoTexto.trim()) { setComentError('Escribe un comentario.'); return; }
    if (nuevaVal === 0)      { setComentError('Selecciona una valoración.'); return; }

    try {
      setEnviando(true);
      const nuevo = await comentariosApi.crear(id, nuevoTexto.trim(), nuevaVal);
      setComentarios(prev => [nuevo, ...prev]);
      // Actualizar promedio
      const res = await comentariosApi.getResumen(id);
      setResumen(res);
      setNuevoTexto('');
      setNuevaVal(0);
    } catch {
      setComentError('Error al enviar el comentario. Intenta de nuevo.');
    } finally {
      setEnviando(false);
    }
  };

  const handleEliminarComentario = async (comentId) => {
    if (!window.confirm('¿Eliminar tu comentario?')) return;
    try {
      await comentariosApi.eliminar(comentId);
      setComentarios(prev => prev.filter(c => c.id !== comentId));
      const res = await comentariosApi.getResumen(id);
      setResumen(res);
    } catch {
      alert('No se pudo eliminar el comentario.');
    }
  };

  // ── Helpers ───────────────────────────────────────────────
  const formatFecha = (iso) =>
    new Date(iso).toLocaleDateString('es-CL', { day: '2-digit', month: 'short', year: 'numeric' });

  // ── Render ────────────────────────────────────────────────
  if (loading) return (
    <div className="loading-center" style={{ minHeight: '60vh' }}>
      <div className="spinner" />
      <p>Cargando receta…</p>
    </div>
  );

  if (error) return (
    <div className="container" style={{ padding: '4rem 1.5rem' }}>
      <div className="alert alert-error">{error}</div>
      <button className="btn btn-outline" onClick={() => navigate(-1)}>← Volver</button>
    </div>
  );

  const imagenes = media.filter(m => m.tipo === 'imagen');
  const videos   = media.filter(m => m.tipo === 'video');

  return (
    <main className="detalle-page">
      <div className="container">

        {/* ── Botón volver ─────────────────────────────────── */}
        <button className="btn btn-ghost btn-sm detalle-back" onClick={() => navigate(-1)}>
          ← Volver
        </button>

        {/* ── Cabecera ──────────────────────────────────────── */}
        <div className="detalle-header">
          <div className="detalle-img-wrap">
            <img
              src={receta.imagen || 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800'}
              alt={receta.nombre}
              className="detalle-img"
              onError={e => { e.target.src = 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800'; }}
            />
          </div>

          <div className="detalle-info">
            {/* Badges */}
            <div className="detalle-badges">
              {receta.tipoCocina && <span className="badge badge-accent">{receta.tipoCocina}</span>}
              {receta.popular    && <span className="badge badge-primary">⭐ Popular</span>}
              {receta.dificultad && <span className="badge badge-muted">{receta.dificultad}</span>}
            </div>

            <h1 className="detalle-titulo">{receta.nombre}</h1>

            {/* Meta */}
            <div className="detalle-meta">
              <span>🕐 {receta.tiempoCoccion} min</span>
              <span>🌍 {receta.paisOrigen || '—'}</span>
              {receta.creadoPor && <span>👨‍🍳 {receta.creadoPor}</span>}
            </div>

            {/* Valoración */}
            <div className="detalle-rating">
              <StarRating value={Math.round(resumen.promedio)} readonly size="md" />
              <span className="rating-info">
                {resumen.promedio > 0
                  ? <><strong>{resumen.promedio.toFixed(1)}</strong> de 5</>
                  : 'Sin valoraciones aún'}
                {resumen.totalComentarios > 0 &&
                  <span className="rating-count">({resumen.totalComentarios} {resumen.totalComentarios === 1 ? 'reseña' : 'reseñas'})</span>
                }
              </span>
            </div>

            {/* Descripción */}
            <p className="detalle-descripcion">{receta.descripcion}</p>

            {/* Botón compartir */}
            <button
              className="btn btn-outline"
              onClick={() => setModalCompartir(true)}
            >
              📤 Compartir receta
            </button>
          </div>
        </div>

        {/* ── Galería multimedia ────────────────────────────── */}
        <section className="detalle-section">
          <h2 className="section-title">📷 Galería</h2>

          {/* Subir archivo */}
          <div className="upload-area">
            <label htmlFor="file-input" className="upload-label">
              <input
                id="file-input"
                type="file"
                accept="image/jpeg,image/png,image/gif,image/webp,video/mp4,video/webm"
                onChange={e => setMediaSelec(e.target.files[0] || null)}
                className="upload-input"
              />
              <div className="upload-drop">
                <span className="upload-icon">📁</span>
                <span>
                  {mediaSelec
                    ? `Seleccionado: ${mediaSelec.name}`
                    : 'Seleccionar foto o video (JPG, PNG, MP4…)'}
                </span>
              </div>
            </label>

            {mediaSelec && (
              <button
                className="btn btn-primary"
                onClick={handleSubirMedia}
                disabled={subiendo}
              >
                {subiendo ? 'Subiendo…' : '⬆️ Subir archivo'}
              </button>
            )}

            {uploadError && <p className="form-error">{uploadError}</p>}
          </div>

          {/* Imágenes */}
          {imagenes.length > 0 && (
            <div className="galeria-grid">
              {imagenes.map(m => (
                <div key={m.id} className="galeria-item">
                  <img
                    src={mediaApi.urlArchivo(m.urlAcceso)}
                    alt={m.nombreOriginal}
                    loading="lazy"
                    onError={e => { e.target.style.display = 'none'; }}
                  />
                  <div className="galeria-overlay">
                    <span className="galeria-nombre">{m.nombreOriginal}</span>
                    {(user?.username === m.subidoPor || user?.role === 'ADMIN') && (
                      <button
                        className="btn btn-sm galeria-delete"
                        onClick={() => handleEliminarMedia(m.id)}
                      >
                        🗑️
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}

          {/* Videos */}
          {videos.length > 0 && (
            <div className="videos-list">
              <h3 className="videos-title">🎬 Videos</h3>
              {videos.map(m => (
                <div key={m.id} className="video-item">
                  <video controls className="video-player">
                    <source src={mediaApi.urlArchivo(m.urlAcceso)} type={m.mimeType} />
                    Tu navegador no soporta video HTML5.
                  </video>
                  <div className="video-meta">
                    <span>{m.nombreOriginal}</span>
                    {(user?.username === m.subidoPor || user?.role === 'ADMIN') && (
                      <button className="btn btn-ghost btn-sm" onClick={() => handleEliminarMedia(m.id)}>
                        🗑️ Eliminar
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}

          {media.length === 0 && !subiendo && (
            <p className="empty-msg">Aún no hay fotos ni videos. ¡Sé el primero en subir!</p>
          )}
        </section>

        {/* ── Comentarios y valoraciones ────────────────────── */}
        <section className="detalle-section">
          <h2 className="section-title">
            💬 Comentarios
            {resumen.totalComentarios > 0 && (
              <span className="comentarios-count"> ({resumen.totalComentarios})</span>
            )}
          </h2>

          {/* Formulario de nuevo comentario */}
          <form className="comentario-form" onSubmit={handleComentario}>
            <h3 className="comentario-form-title">Deja tu reseña</h3>

            <div className="form-group">
              <label className="form-label">Tu valoración</label>
              <StarRating
                value={nuevaVal}
                onChange={setNuevaVal}
                size="lg"
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="comentario-texto">
                Tu comentario
              </label>
              <textarea
                id="comentario-texto"
                className="input"
                placeholder="¿Qué te pareció esta receta? ¿Tienes algún truco o variación?"
                value={nuevoTexto}
                onChange={e => setNuevoTexto(e.target.value)}
                maxLength={1000}
                rows={3}
              />
              <small className="char-count">{nuevoTexto.length}/1000</small>
            </div>

            {comentError && <div className="alert alert-error">{comentError}</div>}

            <button type="submit" className="btn btn-primary" disabled={enviando}>
              {enviando ? 'Enviando…' : '📝 Publicar comentario'}
            </button>
          </form>

          {/* Lista de comentarios */}
          <div className="comentarios-lista">
            {comentarios.length === 0 ? (
              <p className="empty-msg">No hay comentarios aún. ¡Sé el primero!</p>
            ) : (
              comentarios.map(c => (
                <div key={c.id} className="comentario-item animate-fade-up">
                  <div className="comentario-header">
                    <div className="comentario-avatar">
                      {c.autor.charAt(0).toUpperCase()}
                    </div>
                    <div className="comentario-meta">
                      <strong className="comentario-autor">{c.autor}</strong>
                      <StarRating value={c.valoracion} readonly size="sm" />
                    </div>
                    <time className="comentario-fecha">{formatFecha(c.fechaComentario)}</time>
                  </div>
                  <p className="comentario-texto">{c.texto}</p>

                  {/* Eliminar solo si es el autor o ADMIN */}
                  {(user?.username === c.autor || user?.role === 'ADMIN') && (
                    <button
                      className="btn btn-ghost btn-sm comentario-delete"
                      onClick={() => handleEliminarComentario(c.id)}
                    >
                      🗑️ Eliminar
                    </button>
                  )}
                </div>
              ))
            )}
          </div>
        </section>
      </div>

      {/* ── Modal de compartir ────────────────────────────── */}
      {modalCompartir && (
        <ModalCompartir
          receta={receta}
          onClose={() => setModalCompartir(false)}
        />
      )}
    </main>
  );
}
