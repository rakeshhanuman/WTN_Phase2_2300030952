import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('ep_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401 && !err.config?.url?.includes('/auth/login')) {
      localStorage.removeItem('ep_token');
      localStorage.removeItem('ep_user');
    }
    return Promise.reject(err);
  }
);

export const extractError = (err) =>
  err?.response?.data?.message || err?.response?.data?.error || err?.message || 'Something went wrong.';

export default api;
