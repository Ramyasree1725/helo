import axios from 'axios';

const api = axios.create({
  baseURL: '/api/v1'
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('mineops_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401 && !err.config.url?.includes('/auth/login')) {
      localStorage.removeItem('mineops_token');
      localStorage.removeItem('mineops_user');
      window.location.href = '/login';
    }
    return Promise.reject(err);
  }
);

export default api;
