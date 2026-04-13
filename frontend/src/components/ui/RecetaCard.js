import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import './RecetaCard.css';


export default function RecetaCard({ receta, promedio }) {
  const { isAuth } = useAuth();
  const destino = isAuth ? `/recetas/${receta.id}` : '/login';

  // Mapear dificultad a clase CSS
  const dificultadClass = {
    'Fácil': 'facil',
    'Media': 'media',
    'Difícil': 'dificil',
  }[receta.dificultad] || 'media';

  const estrellas = Math.round(promedio || 0);

  return (
    <Link to={destino} className="receta-card" title={receta.nombre}>

      {/* Imagen de portada */}
      <div className="receta-card-img">
        <img
          src={receta.imagen || 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400&q=70'}
          alt={receta.nombre}
          loading="lazy"
          onError={(e) => {
            e.target.src = 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400&q=70';
          }}
        />
        {/* Badge de dificultad */}
        <span className={`dificultad-badge dificultad-${dificultadClass}`}>
          {receta.dificultad}
        </span>
        {/* Badge popular */}
        {receta.popular && (
          <span className="popular-badge">⭐ Popular</span>
        )}
      </div>

      {/* Contenido */}
      <div className="receta-card-body">
        <div className="receta-card-meta">
          <span className="badge badge-accent">{receta.tipoCocina || 'Internacional'}</span>
          <span className="receta-tiempo">🕐 {receta.tiempoCoccion} min</span>
        </div>

        <h3 className="receta-card-title">{receta.nombre}</h3>

        <p className="receta-card-desc">
          {receta.descripcion
            ? receta.descripcion.substring(0, 90) + (receta.descripcion.length > 90 ? '…' : '')
            : 'Sin descripción'}
        </p>

        <div className="receta-card-footer">
          {/* Valoración */}
          {promedio > 0 && (
            <div className="stars">
              {[1,2,3,4,5].map(n => (
                <span key={n} className={`star ${n <= estrellas ? 'filled' : ''}`}>★</span>
              ))}
              <span className="promedio-txt">{promedio.toFixed(1)}</span>
            </div>
          )}

          <span className="receta-pais">🌍 {receta.paisOrigen || '—'}</span>
        </div>
      </div>
    </Link>
  );
}
