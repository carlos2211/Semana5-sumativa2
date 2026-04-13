import React, { useState } from 'react';
import { useNavigate, useLocation, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { authApi } from '../api';
import './Login.css';

export default function Login() {
  const { login } = useAuth();
  const navigate  = useNavigate();
  const location  = useLocation();

  // Redirigir a la página original si venía de una ruta protegida
  const destino = location.state?.from?.pathname || '/';

  const [form, setForm]       = useState({ username: '', password: '' });
  const [error, setError]     = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) =>
    setForm(prev => ({ ...prev, [e.target.name]: e.target.value }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    // Validación básica en frontend
    if (!form.username.trim() || !form.password.trim()) {
      setError('Completa usuario y contraseña.');
      return;
    }

    try {
      setLoading(true);
      const data = await authApi.login(form.username.trim(), form.password);
      login(data);           // guarda en AuthContext + localStorage
      navigate(destino, { replace: true });
    } catch (err) {
      const msg = err.response?.data?.error || 'Credenciales inválidas.';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  // Login rápido con usuario de prueba
  const loginRapido = (username, password) => {
    setForm({ username, password });
  };

  return (
    <div className="login-page">
      <div className="login-deco" aria-hidden="true">
        <img
          src="https://images.unsplash.com/photo-1528712306091-ed0763094c98?w=800&q=80"
          alt=""
        />
        <div className="login-deco-overlay" />
        <div className="login-deco-text">
          <span className="login-deco-icon">🍽️</span>
          <h2>Comparte tu<br />pasión por<br />la cocina</h2>
        </div>
      </div>

      <div className="login-form-wrapper">
        <div className="login-form-card">
          <Link to="/" className="login-back">← Volver al inicio</Link>

          <div className="login-header">
            <h1>Iniciar Sesión</h1>
            <p>Ingresa tus credenciales para acceder a todas las funciones.</p>
          </div>

          {error && <div className="alert alert-error">{error}</div>}

          <form onSubmit={handleSubmit} noValidate>
            <div className="form-group">
              <label className="form-label" htmlFor="username">Usuario</label>
              <input
                id="username"
                name="username"
                type="text"
                className="input"
                placeholder="chef, maria, admin…"
                value={form.username}
                onChange={handleChange}
                autoComplete="username"
                autoFocus
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="password">Contraseña</label>
              <input
                id="password"
                name="password"
                type="password"
                className="input"
                placeholder="••••••••"
                value={form.password}
                onChange={handleChange}
                autoComplete="current-password"
              />
            </div>

            <button
              type="submit"
              className="btn btn-primary btn-lg login-btn"
              disabled={loading}
            >
              {loading ? 'Ingresando…' : 'Ingresar'}
            </button>
          </form>

          {/* Accesos rápidos para pruebas */}
          <div className="login-demo">
            <p className="login-demo-title">Usuarios de prueba:</p>
            <div className="login-demo-btns">
              {[
                { u: 'chef',  p: 'chef123',  label: '👨‍🍳 chef'  },
                { u: 'maria', p: 'maria456', label: '👩‍🍳 maria' },
                { u: 'admin', p: 'admin789', label: '🔑 admin' },
              ].map(({ u, p, label }) => (
                <button
                  key={u}
                  type="button"
                  className="btn btn-ghost btn-sm"
                  onClick={() => loginRapido(u, p)}
                >
                  {label}
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
