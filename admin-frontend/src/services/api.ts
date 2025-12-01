import axios, { type AxiosError, type AxiosRequestConfig } from 'axios';
import type { AuthStore } from '@/stores/auth';

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
});

let interceptorsConfigured = false;

export const configureApiClient = (authStore: AuthStore) => {
  if (interceptorsConfigured) {
    return apiClient;
  }

  apiClient.interceptors.request.use((config) => {
    const token = authStore.token;
    console.log('[API] Request interceptor - token exists:', !!token, 'url:', config.url);
    if (token) {
      config.headers = config.headers ?? {};
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  });

  apiClient.interceptors.response.use(
    (response) => response,
    async (error: AxiosError) => {
      const originalRequest = error.config as (AxiosRequestConfig & { _retry?: boolean }) | undefined;
      if (error.response?.status === 401 && originalRequest && !originalRequest._retry) {
        originalRequest._retry = true;
        await authStore.refreshToken();
        const newToken = authStore.token;
        if (newToken && originalRequest.headers) {
          originalRequest.headers.Authorization = `Bearer ${newToken}`;
        }
        return apiClient(originalRequest);
      }

      throw error;
    },
  );

  interceptorsConfigured = true;
  return apiClient;
};

export default apiClient;
