import axios from 'axios';


const URLS = {
  auth:        'http://localhost:8081',
  recetas:     'http://localhost:8082',
  media:       'http://localhost:8083',
  social:      'http://localhost:8084',
  comentarios: 'http://localhost:8085',
};

function crearCliente(baseURL) {
  const client = axios.create({ baseURL, timeout: 15000 });

  // Inyectar JWT en cada petición automáticamente
  client.interceptors.request.use((config) => {
    const token = localStorage.getItem('recetas_token');
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  });

  // Si el servidor responde 401, hacer logout automático
  client.interceptors.response.use(
    (res) => res,
    (error) => {
      if (error.response?.status === 401) {
        window.dispatchEvent(new Event('auth:logout'));
      }
      return Promise.reject(error);
    }
  );

  return client;
}

export const authClient        = crearCliente(URLS.auth);
export const recetasClient     = crearCliente(URLS.recetas);
export const mediaClient       = crearCliente(URLS.media);
export const socialClient      = crearCliente(URLS.social);
export const comentariosClient = crearCliente(URLS.comentarios);

// ── API de Autenticación ──────────────────────────────────────
export const authApi = {
  login: (username, password) =>
    authClient.post('/api/auth/login', { username, password }).then(r => r.data),
};

// ── API de Recetas ────────────────────────────────────────────
export const recetasApi = {
  getPublicas: () =>
    recetasClient.get('/api/recetas/publicas').then(r => r.data),
  buscar: (q) =>
    recetasClient.get('/api/recetas/buscar', { params: { q } }).then(r => r.data),
  getPorId: (id) =>
    recetasClient.get(`/api/recetas/${id}`).then(r => r.data),
  getTodas: () =>
    recetasClient.get('/api/recetas').then(r => r.data),
  crear: (data) =>
    recetasClient.post('/api/recetas', data).then(r => r.data),
  actualizar: (id, data) =>
    recetasClient.put(`/api/recetas/${id}`, data).then(r => r.data),
  eliminar: (id) =>
    recetasClient.delete(`/api/recetas/${id}`).then(r => r.data),
};

// ── API de Multimedia ─────────────────────────────────────────
export const mediaApi = {
  listarPorReceta: (recetaId, tipo) => {
    const params = tipo ? { tipo } : {};
    return mediaClient.get(`/api/media/receta/${recetaId}`, { params }).then(r => r.data);
  },
  subirArchivo: (recetaId, file) => {
    const form = new FormData();
    form.append('archivo', file);
    return mediaClient.post(`/api/media/receta/${recetaId}`, form, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }).then(r => r.data);
  },
  eliminar: (id) =>
    mediaClient.delete(`/api/media/${id}`).then(r => r.data),
  urlArchivo: (urlAcceso) =>
    `http://localhost:8083${urlAcceso}`,
};

// ── API de Redes Sociales ─────────────────────────────────────
export const socialApi = {
  getLinks: (recetaId, nombre) =>
    socialClient.get(`/api/social/links/${recetaId}`, { params: { nombre } }).then(r => r.data),
  registrar: (recetaId, recetaNombre, redSocial) =>
    socialClient.post('/api/social/compartir', { recetaId, recetaNombre, redSocial }).then(r => r.data),
};

// ── API de Comentarios ────────────────────────────────────────
export const comentariosApi = {
  listarPorReceta: (recetaId) =>
    comentariosClient.get(`/api/comentarios/receta/${recetaId}`).then(r => r.data),
  getResumen: (recetaId) =>
    comentariosClient.get(`/api/comentarios/receta/${recetaId}/resumen`).then(r => r.data),
  crear: (recetaId, texto, valoracion) =>
    comentariosClient.post(`/api/comentarios/receta/${recetaId}`, { texto, valoracion }).then(r => r.data),
  editar: (id, texto, valoracion) =>
    comentariosClient.put(`/api/comentarios/${id}`, { texto, valoracion }).then(r => r.data),
  eliminar: (id) =>
    comentariosClient.delete(`/api/comentarios/${id}`).then(r => r.data),
};
