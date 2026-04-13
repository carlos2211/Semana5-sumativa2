import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';


const AuthContext = createContext(null);

const TOKEN_KEY = 'recetas_token';
const USER_KEY  = 'recetas_user';

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem(TOKEN_KEY));
  const [user,  setUser]  = useState(() => {
    const raw = localStorage.getItem(USER_KEY);
    try { return raw ? JSON.parse(raw) : null; } catch { return null; }
  });

  /**
   * Guarda token y datos del usuario tras un login exitoso.
   * @param {object} data – respuesta de POST /api/auth/login
   */
  const login = useCallback((data) => {
    localStorage.setItem(TOKEN_KEY, data.token);
    const userData = { username: data.username, role: data.role };
    localStorage.setItem(USER_KEY, JSON.stringify(userData));
    setToken(data.token);
    setUser(userData);
  }, []);

  /** Limpia todo el estado de autenticación. */
  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    setToken(null);
    setUser(null);
  }, []);

  // Escuchar evento global 'auth:logout' disparado por el interceptor de Axios
  // cuando el servidor retorna 401 (token expirado o inválido)
  useEffect(() => {
    const handler = () => logout();
    window.addEventListener('auth:logout', handler);
    return () => window.removeEventListener('auth:logout', handler);
  }, [logout]);

  const value = {
    user,
    token,
    login,
    logout,
    isAuth: !!token && !!user,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

/** Hook para consumir el contexto de autenticación. */
export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth debe usarse dentro de <AuthProvider>');
  return ctx;
}
