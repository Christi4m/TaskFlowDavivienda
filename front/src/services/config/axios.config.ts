import axios, { AxiosError, InternalAxiosRequestConfig } from "axios";
import ENV from "../../config/env";
import {
  getAccessToken,
  getRefreshToken,
  saveTokens,
  clearTokens,
  triggerSessionExpired,
  showGlobalLoader,
  hideGlobalLoader,
} from "../../utils";

/**
 * Instancia Axios centralizada con interceptores
 * Equivalente a services/config/axios.config.ts de Flowin
 *
 * - Request: adjunta Bearer token
 * - Response 401: intenta refresh (cola de peticiones concurrentes)
 * - Response 403: force logout
 * - Loading global automático
 */
const api = axios.create({
  baseURL: ENV.API_URL,
  headers: { "Content-Type": "application/json" },
  timeout: 15000,
});

// ─── Debug logging (dev only) ───────────────────
if (__DEV__) {
  api.interceptors.request.use((config) => {
    console.log(
      `[API] ${config.method?.toUpperCase()} ${config.baseURL}${config.url}`,
    );
    return config;
  });
  api.interceptors.response.use(
    (res) => {
      console.log(`[API] ${res.status} ${res.config.url}`);
      return res;
    },
    (err) => {
      console.log(`[API ERROR] ${err.config?.url} → ${err.message}`);
      return Promise.reject(err);
    },
  );
}

// ─── Loading counter ────────────────────────────────────
let activeRequests = 0;

function incrementLoader(): void {
  if (activeRequests === 0) showGlobalLoader();
  activeRequests++;
}

function decrementLoader(): void {
  activeRequests--;
  if (activeRequests <= 0) {
    activeRequests = 0;
    hideGlobalLoader();
  }
}

// ─── Token refresh queue (patrón Flowin) ──────────────
let isRefreshing = false;
let failedQueue: Array<{
  resolve: (token: string) => void;
  reject: (error: unknown) => void;
}> = [];

function processQueue(error: unknown, token: string | null = null): void {
  failedQueue.forEach((promise) => {
    if (error) {
      promise.reject(error);
    } else {
      promise.resolve(token!);
    }
  });
  failedQueue = [];
}

// ─── Request interceptor ──────────────────────────────
api.interceptors.request.use(
  async (config: InternalAxiosRequestConfig) => {
    // No mostrar loader para refresh
    if (!config.url?.includes("/auth/refresh")) {
      incrementLoader();
    }

    const token = await getAccessToken();
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    decrementLoader();
    return Promise.reject(error);
  },
);

// ─── Response interceptor ─────────────────────────────
api.interceptors.response.use(
  (response) => {
    if (!response.config.url?.includes("/auth/refresh")) {
      decrementLoader();
    }
    return response;
  },
  async (error: AxiosError) => {
    const originalRequest = error.config as InternalAxiosRequestConfig & {
      _retry?: boolean;
    };

    if (!originalRequest.url?.includes("/auth/refresh")) {
      decrementLoader();
    }

    // 401 → intentar refresh
    if (error.response?.status === 401 && !originalRequest._retry) {
      if (isRefreshing) {
        return new Promise<string>((resolve, reject) => {
          failedQueue.push({ resolve, reject });
        }).then((token) => {
          if (originalRequest.headers) {
            originalRequest.headers.Authorization = `Bearer ${token}`;
          }
          return api(originalRequest);
        });
      }

      originalRequest._retry = true;
      isRefreshing = true;

      try {
        const refreshToken = await getRefreshToken();
        if (!refreshToken) throw new Error("No refresh token");

        const { data } = await axios.post(
          `${ENV.API_URL}/api/v1/auth/refresh`,
          {
            refreshToken,
          },
        );

        await saveTokens(data.accessToken, data.refreshToken);
        processQueue(null, data.accessToken);

        if (originalRequest.headers) {
          originalRequest.headers.Authorization = `Bearer ${data.accessToken}`;
        }
        return api(originalRequest);
      } catch (refreshError) {
        processQueue(refreshError, null);
        await clearTokens();
        triggerSessionExpired();
        return Promise.reject(refreshError);
      } finally {
        isRefreshing = false;
      }
    }

    // 403 → force logout
    if (error.response?.status === 403) {
      await clearTokens();
      triggerSessionExpired();
    }

    return Promise.reject(error);
  },
);

export default api;
