import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { recetasApi } from '../api';
import './MisRecetas.css';

// Valores iniciales del formulario de receta
const FORM_INICIAL = {
  nombre: '', tipoCocina: '', paisOrigen: '', dificultad: 'Media',
  tiempoCoccion: 30, descripcion: '', imagen: '', popular: false,
};


export default function MisRecetas() {
  const { user } = useAuth();

  const [recetas,   setRecetas]   = useState([]);
  const [loading,   setLoading]   = useState(true);
  const [error,     setError]     = useState(null);
  const [mostrarForm, setMostrarForm] = useState(false);
  const [editando,  setEditando]  = useState(null); // id de la receta en edición
  const [form,      setForm]      = useState(FORM_INICIAL);
  const [guardando, setGuardando] = useState(false);
  const [formError, setFormError] = useState('');
  const [exito,     setExito]     = useState('');

  useEffect(() => { cargarRecetas(); }, []); // eslint-disable-line

  const cargarRecetas = async () => {
    try {
      setLoading(true);
      const data = await recetasApi.getTodas();
      setRecetas(data);
    } catch {
      setError('No se pudieron cargar las recetas.');
    } finally {
      setLoading(false);
    }
  };

  // ── Formulario ────────────────────────────────────────────
  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setForm(prev => ({ ...prev, [name]: type === 'checkbox' ? checked : value }));
  };

  const abrirFormNueva = () => {
    setForm(FORM_INICIAL);
    setEditando(null);
    setFormError('');
    setMostrarForm(true);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const abrirFormEditar = (receta) => {
    setForm({
      nombre:       receta.nombre,
      tipoCocina:   receta.tipoCocina   || '',
      paisOrigen:   receta.paisOrigen   || '',
      dificultad:   receta.dificultad   || 'Media',
      tiempoCoccion: receta.tiempoCoccion,
      descripcion:  receta.descripcion  || '',
      imagen:       receta.imagen       || '',
      popular:      receta.popular,
    });
    setEditando(receta.id);
    setFormError('');
    setMostrarForm(true);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const cancelar = () => { setMostrarForm(false); setEditando(null); setFormError(''); };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setFormError('');

    // Validación básica
    if (!form.nombre.trim()) { setFormError('El nombre es obligatorio.'); return; }
    if (form.tiempoCoccion < 1) { setFormError('El tiempo debe ser al menos 1 minuto.'); return; }

    try {
      setGuardando(true);
      const payload = { ...form, tiempoCoccion: Number(form.tiempoCoccion) };

      if (editando) {
        const actualizada = await recetasApi.actualizar(editando, payload);
        setRecetas(prev => prev.map(r => r.id === editando ? actualizada : r));
        setExito('Receta actualizada correctamente.');
      } else {
        const nueva = await recetasApi.crear(payload);
        setRecetas(prev => [nueva, ...prev]);
        setExito('Receta creada correctamente.');
      }
      setMostrarForm(false);
      setEditando(null);
      setTimeout(() => setExito(''), 3000);
    } catch (e) {
      setFormError(e.response?.data?.error || 'Error al guardar la receta.');
    } finally {
      setGuardando(false);
    }
  };

  const handleEliminar = async (id, nombre) => {
    if (!window.confirm(`¿Eliminar "${nombre}"? Esta acción no se puede deshacer.`)) return;
    try {
      await recetasApi.eliminar(id);
      setRecetas(prev => prev.filter(r => r.id !== id));
      setExito('Receta eliminada.');
      setTimeout(() => setExito(''), 2500);
    } catch {
      alert('No se pudo eliminar la receta.');
    }
  };

  return (
    <main className="mis-recetas-page">
      <div className="container">

        {/* ── Encabezado ────────────────────────────────────── */}
        <div className="mis-header">
          <div>
            <h1 className="section-title">Mis Recetas</h1>
            <p className="mis-subtitle">
              Hola, <strong>{user?.username}</strong> — aquí puedes gestionar todas las recetas.
            </p>
          </div>
          {!mostrarForm && (
            <button className="btn btn-primary" onClick={abrirFormNueva}>
              + Nueva Receta
            </button>
          )}
        </div>

        {exito && <div className="alert alert-success">{exito}</div>}

        {/* ── Formulario crear/editar ───────────────────────── */}
        {mostrarForm && (
          <div className="receta-form-card animate-fade-up">
            <h2 className="form-card-title">
              {editando ? '✏️ Editar Receta' : '➕ Nueva Receta'}
            </h2>

            {formError && <div className="alert alert-error">{formError}</div>}

            <form onSubmit={handleSubmit} className="receta-form">
              <div className="form-row">
                <div className="form-group">
                  <label className="form-label">Nombre *</label>
                  <input name="nombre" className="input" value={form.nombre}
                    onChange={handleChange} placeholder="Ej: Pasta Carbonara" required />
                </div>
                <div className="form-group">
                  <label className="form-label">Tipo de cocina</label>
                  <input name="tipoCocina" className="input" value={form.tipoCocina}
                    onChange={handleChange} placeholder="Ej: Italiana" />
                </div>
              </div>

              <div className="form-row">
                <div className="form-group">
                  <label className="form-label">País de origen</label>
                  <input name="paisOrigen" className="input" value={form.paisOrigen}
                    onChange={handleChange} placeholder="Ej: Italia" />
                </div>
                <div className="form-group">
                  <label className="form-label">Dificultad</label>
                  <select name="dificultad" className="input" value={form.dificultad}
                    onChange={handleChange}>
                    <option value="Fácil">Fácil</option>
                    <option value="Media">Media</option>
                    <option value="Difícil">Difícil</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Tiempo (minutos)</label>
                  <input name="tiempoCoccion" type="number" min="1" max="1440"
                    className="input" value={form.tiempoCoccion} onChange={handleChange} />
                </div>
              </div>

              <div className="form-group">
                <label className="form-label">Descripción</label>
                <textarea name="descripcion" className="input" value={form.descripcion}
                  onChange={handleChange} rows={3}
                  placeholder="Describe la receta, ingredientes clave, técnica…" />
              </div>

              <div className="form-group">
                <label className="form-label">URL de imagen de portada</label>
                <input name="imagen" type="url" className="input" value={form.imagen}
                  onChange={handleChange} placeholder="https://…" />
              </div>

              <div className="form-group form-check">
                <label className="check-label">
                  <input name="popular" type="checkbox" checked={form.popular}
                    onChange={handleChange} />
                  <span>Marcar como receta popular (aparece en portada)</span>
                </label>
              </div>

              <div className="form-actions">
                <button type="button" className="btn btn-ghost" onClick={cancelar}>
                  Cancelar
                </button>
                <button type="submit" className="btn btn-primary" disabled={guardando}>
                  {guardando ? 'Guardando…' : editando ? 'Actualizar' : 'Crear Receta'}
                </button>
              </div>
            </form>
          </div>
        )}

        {/* ── Lista de recetas ──────────────────────────────── */}
        {loading && (
          <div className="loading-center"><div className="spinner" /><p>Cargando…</p></div>
        )}
        {error && <div className="alert alert-error">{error}</div>}

        {!loading && !error && (
          <>
            <p className="mis-count">{recetas.length} receta{recetas.length !== 1 ? 's' : ''} en total</p>

            {recetas.length === 0 ? (
              <div className="mis-empty">
                <div className="mis-empty-icon">🍳</div>
                <h3>Aún no hay recetas</h3>
                <p>Crea la primera receta de la comunidad.</p>
                <button className="btn btn-primary" onClick={abrirFormNueva}>+ Crear receta</button>
              </div>
            ) : (
              <div className="mis-tabla-wrap">
                <table className="mis-tabla">
                  <thead>
                    <tr>
                      <th>Receta</th>
                      <th>Tipo</th>
                      <th>Dificultad</th>
                      <th>Tiempo</th>
                      <th>Popular</th>
                      <th>Acciones</th>
                    </tr>
                  </thead>
                  <tbody>
                    {recetas.map(r => (
                      <tr key={r.id} className="animate-fade-in">
                        <td>
                          <div className="tabla-receta-nombre">
                            <img
                              src={r.imagen || 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=60'}
                              alt={r.nombre}
                              className="tabla-thumb"
                              onError={e => { e.target.style.display = 'none'; }}
                            />
                            <div>
                              <strong>{r.nombre}</strong>
                              <small>{r.paisOrigen || '—'}</small>
                            </div>
                          </div>
                        </td>
                        <td><span className="badge badge-accent">{r.tipoCocina || '—'}</span></td>
                        <td>
                          <span className={`badge ${
                            r.dificultad === 'Fácil' ? 'badge-accent' :
                            r.dificultad === 'Difícil' ? 'badge-primary' : 'badge-muted'
                          }`}>{r.dificultad || '—'}</span>
                        </td>
                        <td>{r.tiempoCoccion} min</td>
                        <td>{r.popular ? '⭐' : '—'}</td>
                        <td>
                          <div className="tabla-acciones">
                            <Link to={`/recetas/${r.id}`} className="btn btn-ghost btn-sm">
                              👁️ Ver
                            </Link>
                            <button className="btn btn-outline btn-sm" onClick={() => abrirFormEditar(r)}>
                              ✏️ Editar
                            </button>
                            <button
                              className="btn btn-sm btn-danger"
                              onClick={() => handleEliminar(r.id, r.nombre)}
                            >
                              🗑️
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </>
        )}
      </div>
    </main>
  );
}
