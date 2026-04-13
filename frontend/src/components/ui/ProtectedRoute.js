import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

/**
 * ProtectedRoute – wrapper de rutas privadas.
 *
 * Si el usuario no está autenticado, redirige a /login
 * guardando la URL original para redirigir de vuelta después del login.
 *
 * Uso:
 *   <Route path="/mis-recetas" element={<ProtectedRoute><MisRecetas /></ProtectedRoute>} />
 */
export default function ProtectedRoute({ children }) {
  const { isAuth } = useAuth();
  const location = useLocation();

  if (!isAuth) {
    // Guardar la ruta intentada para redirigir después del login
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  return children;
}
