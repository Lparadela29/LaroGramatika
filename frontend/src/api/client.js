import axios from 'axios';

export const TOKEN_KEY = 'lg_token';

const api = axios.create({
  baseURL: (import.meta.env.VITE_API_URL || 'http://localhost:8080') + '/api',
  timeout: 15000,
});

api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem(TOKEN_KEY);
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

let onUnauthorized = () => {};
export function setUnauthorizedHandler(fn) {
  onUnauthorized = fn;
}

api.interceptors.response.use(
  (res) => res,
  (err) => {
    const url = err.config?.url || '';
    if (err.response?.status === 401 && !url.startsWith('/auth/')) onUnauthorized();
    return Promise.reject(err);
  },
);

/** Friendly Filipino message from an API error (SRS NFR-U: no technical errors shown to children). */
export function errorMessage(err, fallback = 'May problema. Subukan ulit.') {
  if (!err.response) return 'Walang koneksyon. Suriin ang internet at subukan ulit.';
  return err.response.data?.message || fallback;
}

export default api;
