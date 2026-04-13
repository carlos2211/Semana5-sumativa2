import React from 'react';
import { Link } from 'react-router-dom';
import './Footer.css';

export default function Footer() {
  return (
    <footer className="footer">
      <div className="container footer-inner">
        <div className="footer-brand">
          <span className="footer-icon"></span>
          <span className="footer-name">RecetasApp</span>
          <p className="footer-desc">
            Comparte tu pasión por la cocina con el mundo.
          </p>
        </div>

        <nav className="footer-links">
          <Link to="/">Inicio</Link>
          <Link to="/buscar">Buscar</Link>
          <Link to="/login">Iniciar Sesión</Link>
        </nav>

        <div className="footer-tech">
          <p className="footer-tech-title">Stack tecnológico</p>
          <div className="footer-badges">
            
          </div>
        </div>
      </div>

      <div className="footer-bottom">
        <p>© {new Date().getFullYear()} RecetasApp — ISY2202 Seguridad y Calidad en el Desarrollo de Software</p>
      </div>
    </footer>
  );
}
