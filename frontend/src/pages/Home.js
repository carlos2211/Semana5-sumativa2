import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import RecetaCard from '../components/ui/RecetaCard';
import { recetasApi, comentariosApi } from '../api';
import './Home.css';


export default function Home() {
  const [recientes, setRecientes] = useState([]);
  const [populares, setPopulares] = useState([]);
  const [promedios, setPromedios] = useState({}); // { [recetaId]: promedio }
  const [loading, setLoading]     = useState(true);
  const [error, setError]         = useState(null);

  useEffect(() => {
    async function cargar() {
      try {
        setLoading(true);
        const data = await recetasApi.getPublicas();
        setRecientes(data.recientes || []);
        setPopulares(data.populares || []);

        // Cargar promedios de valoración para todas las recetas (en paralelo)
        const todas = [...(data.recientes || []), ...(data.populares || [])];
        const idsUnicos = [...new Set(todas.map(r => r.id))];

        const promediosData = await Promise.allSettled(
          idsUnicos.map(id => comentariosApi.getResumen(id).then(r => ({ id, promedio: r.promedio })))
        );

        const mapa = {};
        promediosData.forEach(result => {
          if (result.status === 'fulfilled') {
            mapa[result.value.id] = result.value.promedio;
          }
        });
        setPromedios(mapa);

      } catch (e) {
        setError('No se pudo cargar las recetas. Verifica que el servidor esté activo.');
      } finally {
        setLoading(false);
      }
    }
    cargar();
  }, []);

  return (
    <main className="home-page">

      {/* ── Hero ─────────────────────────────────────────────── */}
      <section className="hero">
        <div className="hero-bg" aria-hidden="true">
          <div className="hero-blob hero-blob-1" />
          <div className="hero-blob hero-blob-2" />
        </div>
        <div className="container hero-content">
          <div className="hero-text">
            <p className="hero-eyebrow">Bienvenido a</p>
            <h1 className="hero-title">
              Descubre & Comparte<br />
              <em>Recetas Increíbles</em>
            </h1>
            <p className="hero-subtitle">
              Explora cocinas del mundo, comenta tus favoritas y comparte
              las tuyas con la comunidad.
            </p>
            <div className="hero-actions">
              <Link to="/buscar" className="btn btn-primary btn-lg">
                🔍 Explorar Recetas
              </Link>
              <Link to="/login" className="btn btn-outline btn-lg">
                Iniciar Sesión
              </Link>
            </div>
          </div>

          {/* Tarjeta decorativa */}
          <div className="hero-card-deco" aria-hidden="true">
            <div className="hero-deco-img">
              <img
                src="https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=500&q=80"
                alt="Cocina"
              />
            </div>
            <div className="hero-deco-badge">
              <span>🍴</span>
              <div>
                <strong>+50 recetas</strong>
                <small>de todo el mundo</small>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* ── Categorías rápidas ────────────────────────────────── */}
      <section className="categorias-bar">
        <div className="container">
          <div className="categorias-scroll">
            {['🍝 Italiana','🐟 Peruana','🌮 Mexicana','🍣 Japonesa',
              '🥩 Argentina','🥘 Chilena','🧁 Francesa','🍜 Tailandesa'].map(cat => (
              <Link
                key={cat}
                to={`/buscar?q=${cat.split(' ')[1]}`}
                className="categoria-chip"
              >
                {cat}
              </Link>
            ))}
          </div>
        </div>
      </section>

      {/* ── Contenido principal ───────────────────────────────── */}
      <div className="container home-main">

        {loading && (
          <div className="loading-center">
            <div className="spinner" />
            <p>Cargando recetas…</p>
          </div>
        )}

        {error && <div className="alert alert-error">{error}</div>}

        {!loading && !error && (
          <>
            {/* Recetas Recientes */}
            <section className="home-section animate-fade-up">
              <div className="section-header">
                <h2 className="section-title">🕐 Recetas Recientes</h2>
                <Link to="/buscar" className="ver-todas-link">Ver todas →</Link>
              </div>
              {recientes.length === 0 ? (
                <p className="empty-msg">Aún no hay recetas.</p>
              ) : (
                <div className="recetas-grid">
                  {recientes.map((r, i) => (
                    <div
                      key={r.id}
                      className="animate-fade-up"
                      style={{ animationDelay: `${i * 80}ms` }}
                    >
                      <RecetaCard receta={r} promedio={promedios[r.id] || 0} />
                    </div>
                  ))}
                </div>
              )}
            </section>

            {/* Recetas Populares */}
            {populares.length > 0 && (
              <section className="home-section animate-fade-up" style={{ animationDelay: '200ms' }}>
                <div className="section-header">
                  <h2 className="section-title">⭐ Populares</h2>
                </div>
                <div className="recetas-grid">
                  {populares.map((r, i) => (
                    <div
                      key={r.id}
                      className="animate-fade-up"
                      style={{ animationDelay: `${i * 80}ms` }}
                    >
                      <RecetaCard receta={r} promedio={promedios[r.id] || 0} />
                    </div>
                  ))}
                </div>
              </section>
            )}
          </>
        )}
      </div>
    </main>
  );
}
