import React, { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import './Navbar.css';


export default function Navbar() {
  const { isAuth, user, logout } = useAuth();
  const navigate = useNavigate();
  const [menuOpen, setMenuOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/');
    setMenuOpen(false);
  };

  const cerrarMenu = () => setMenuOpen(false);

  return (
    <header className="navbar">
      <div className="navbar-inner container">

        {/* Logo */}
        <Link to="/" className="navbar-brand" onClick={cerrarMenu}>
          <span className="brand-icon"></span>
          <span className="brand-text">
            Recetas<span className="brand-accent">App</span>
          </span>
        </Link>

        {/* Botón hamburguesa (móvil) */}
        <button
          className={`navbar-toggle ${menuOpen ? 'open' : ''}`}
          onClick={() => setMenuOpen(!menuOpen)}
          aria-label="Menú"
        >
          <span /><span /><span />
        </button>

        {/* Links de navegación */}
        <nav className={`navbar-nav ${menuOpen ? 'open' : ''}`}>
          <NavLink to="/" end className="nav-link" onClick={cerrarMenu}>
            Inicio
          </NavLink>
          <NavLink to="/buscar" className="nav-link" onClick={cerrarMenu}>
            Buscar
          </NavLink>

          {isAuth && (
            <NavLink to="/mis-recetas" className="nav-link" onClick={cerrarMenu}>
              Mis Recetas
            </NavLink>
          )}

          <div className="nav-divider" />

          {!isAuth ? (
            <Link to="/login" className="btn btn-primary btn-sm" onClick={cerrarMenu}>
              Iniciar Sesión
            </Link>
          ) : (
            <div className="nav-user">
              <div className="nav-avatar">
                {user.username.charAt(0).toUpperCase()}
              </div>
              <span className="nav-username">{user.username}</span>
              <button className="btn btn-ghost btn-sm" onClick={handleLogout}>
                Salir
              </button>
            </div>
          )}
        </nav>
      </div>
    </header>
  );
}
