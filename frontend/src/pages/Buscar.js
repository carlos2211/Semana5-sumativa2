import React, { useState, useEffect, useCallback } from 'react';
import { useSearchParams } from 'react-router-dom';
import RecetaCard from '../components/ui/RecetaCard';
import { recetasApi, comentariosApi } from '../api';
import './Buscar.css';

/**
 * Página Buscar – búsqueda pública de recetas con filtros.
 *
 * Llama a:
 *   ms-recetas :8082     → GET /api/recetas/buscar?q=...
 *   ms-comentarios :8085 → GET /api/comentarios/receta/:id/resumen (promedios)
 *
 * Lee el parámetro ?q= de la URL para búsquedas desde el hero o las categorías.
 */
export default function Buscar() {
  const [searchParams, setSearchParams] = useSearchParams();
  const qInicial = searchParams.get('q') || '';

  const [query,       setQuery]       = useState(qInicial);
  const [inputVal,    setInputVal]    = useState(qInicial);
  const [resultados,  setResultados]  = useState([]);
  const [promedios,   setPromedios]   = useState({});
  const [loading,     setLoading]     = useState(false);
  const [error,       setError]       = useState(null);
  const [buscado,     setBuscado]     = useState(false);

  // Filtros locales (se aplican sobre los resultados ya cargados)
  const [filtroDificultad, setFiltroDificultad] = useState('');
  const [filtroTipo,       setFiltroTipo]       = useState('');
  const [ordenar,          setOrdenar]          = useState('nombre'); // nombre | tiempo

  // Buscar en el servidor
  const buscar = useCallback(async (q) => {
    try {
      setLoading(true);
      setError(null);
      const data = await recetasApi.buscar(q);
      setResultados(data);
      setBuscado(true);

      // Cargar promedios en paralelo
      const promediosData = await Promise.allSettled(
        data.map(r => comentariosApi.getResumen(r.id).then(res => ({ id: r.id, promedio: res.promedio })))
      );
      const mapa = {};
      promediosData.forEach(res => {
        if (res.status === 'fulfilled') mapa[res.value.id] = res.value.promedio;
      });
      setPromedios(mapa);
    } catch {
      setError('Error al buscar. Intenta de nuevo.');
    } finally {
      setLoading(false);
    }
  }, []);

  // Si viene con ?q= en la URL, buscar automáticamente
  useEffect(() => {
    if (qInicial) buscar(qInicial);
    else buscar(''); // cargar todas
  }, []); // eslint-disable-line

  const handleSubmit = (e) => {
    e.preventDefault();
    const q = inputVal.trim();
    setQuery(q);
    setSearchParams(q ? { q } : {});
    buscar(q);
  };

  // Aplicar filtros y ordenamiento localmente
  const resultadosFiltrados = resultados
    .filter(r => !filtroDificultad || r.dificultad === filtroDificultad)
    .filter(r => !filtroTipo       || r.tipoCocina  === filtroTipo)
    .sort((a, b) => {
      if (ordenar === 'tiempo') return a.tiempoCoccion - b.tiempoCoccion;
      return a.nombre.localeCompare(b.nombre);
    });

  // Tipos únicos para el filtro (extraídos de los resultados)
  const tiposUnicos = [...new Set(resultados.map(r => r.tipoCocina).filter(Boolean))].sort();

  return (
    <main className="buscar-page">
      <div className="container">

        {/* ── Buscador ──────────────────────────────────────── */}
        <div className="buscar-header">
          <h1 className="section-title">Buscar Recetas</h1>
          <p className="buscar-subtitle">
            Encuentra recetas por nombre, tipo de cocina, país o dificultad.
          </p>

          <form className="buscar-form" onSubmit={handleSubmit}>
            <div className="buscar-input-wrap">
              <span className="buscar-icon">🔍</span>
              <input
                type="text"
                className="input buscar-input"
                placeholder="Pasta, sushi, empanada, chilena…"
                value={inputVal}
                onChange={e => setInputVal(e.target.value)}
                autoFocus
              />
              {inputVal && (
                <button
                  type="button"
                  className="buscar-clear"
                  onClick={() => { setInputVal(''); setQuery(''); buscar(''); setSearchParams({}); }}
                >
                  ✕
                </button>
              )}
            </div>
            <button type="submit" className="btn btn-primary btn-lg">Buscar</button>
          </form>
        </div>

        {/* ── Filtros ────────────────────────────────────────── */}
        {buscado && resultados.length > 0 && (
          <div className="buscar-filtros">
            <div className="filtro-group">
              <label className="filtro-label">Dificultad</label>
              <div className="filtro-chips">
                {['', 'Fácil', 'Media', 'Difícil'].map(d => (
                  <button
                    key={d}
                    type="button"
                    className={`filtro-chip ${filtroDificultad === d ? 'active' : ''}`}
                    onClick={() => setFiltroDificultad(d)}
                  >
                    {d || 'Todas'}
                  </button>
                ))}
              </div>
            </div>

            {tiposUnicos.length > 1 && (
              <div className="filtro-group">
                <label className="filtro-label">Tipo de cocina</label>
                <select
                  className="input filtro-select"
                  value={filtroTipo}
                  onChange={e => setFiltroTipo(e.target.value)}
                >
                  <option value="">Todas las cocinas</option>
                  {tiposUnicos.map(t => (
                    <option key={t} value={t}>{t}</option>
                  ))}
                </select>
              </div>
            )}

            <div className="filtro-group">
              <label className="filtro-label">Ordenar por</label>
              <div className="filtro-chips">
                <button
                  type="button"
                  className={`filtro-chip ${ordenar === 'nombre' ? 'active' : ''}`}
                  onClick={() => setOrdenar('nombre')}
                >Nombre</button>
                <button
                  type="button"
                  className={`filtro-chip ${ordenar === 'tiempo' ? 'active' : ''}`}
                  onClick={() => setOrdenar('tiempo')}
                >Tiempo ↑</button>
              </div>
            </div>

            <p className="buscar-count">
              {resultadosFiltrados.length} resultado{resultadosFiltrados.length !== 1 ? 's' : ''}
              {query && <> para <strong>"{query}"</strong></>}
            </p>
          </div>
        )}

        {/* ── Estados ────────────────────────────────────────── */}
        {loading && (
          <div className="loading-center">
            <div className="spinner" />
            <p>Buscando…</p>
          </div>
        )}

        {error && <div className="alert alert-error">{error}</div>}

        {/* ── Resultados ─────────────────────────────────────── */}
        {!loading && buscado && (
          <>
            {resultadosFiltrados.length === 0 ? (
              <div className="buscar-empty">
                <div className="buscar-empty-icon">🍳</div>
                <h3>Sin resultados</h3>
                <p>
                  {query
                    ? `No encontramos recetas para "${query}".`
                    : 'No hay recetas disponibles con esos filtros.'}
                </p>
                <button
                  className="btn btn-outline"
                  onClick={() => { setFiltroDificultad(''); setFiltroTipo(''); }}
                >
                  Limpiar filtros
                </button>
              </div>
            ) : (
              <div className="recetas-grid buscar-grid">
                {resultadosFiltrados.map((r, i) => (
                  <div
                    key={r.id}
                    className="animate-fade-up"
                    style={{ animationDelay: `${i * 50}ms` }}
                  >
                    <RecetaCard receta={r} promedio={promedios[r.id] || 0} />
                  </div>
                ))}
              </div>
            )}
          </>
        )}
      </div>
    </main>
  );
}
