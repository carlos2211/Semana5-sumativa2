import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';

// Layout
import Navbar from './components/layout/Navbar';
import Footer from './components/layout/Footer';
import ProtectedRoute from './components/ui/ProtectedRoute';

// Páginas
import Home          from './pages/Home';
import Buscar        from './pages/Buscar';
import Login         from './pages/Login';
import DetalleReceta from './pages/DetalleReceta';
import MisRecetas    from './pages/MisRecetas';


export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <div style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>

          {/* Navbar sticky en la parte superior */}
          <Navbar />

          {/* Contenido principal */}
          <div style={{ flex: 1 }}>
            <Routes>
              {/* ── Públicas ─────────────────────────────────── */}
              <Route path="/"       element={<Home />} />
              <Route path="/buscar" element={<Buscar />} />
              <Route path="/login"  element={<Login />} />

              {/* ── Privadas ──────────────────────────────────── */}
              <Route
                path="/recetas/:id"
                element={
                  <ProtectedRoute>
                    <DetalleReceta />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/mis-recetas"
                element={
                  <ProtectedRoute>
                    <MisRecetas />
                  </ProtectedRoute>
                }
              />

              {/* ── Fallback ──────────────────────────────────── */}
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </div>

          {/* Footer */}
          <Footer />

        </div>
      </BrowserRouter>
    </AuthProvider>
  );
}
