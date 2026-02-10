import { api } from "./config";
import type { AuthResponse, LoginRequest, RegisterRequest } from "../models";

/**
 * Servicio de autenticación
 * Equivalente a services/auth.service.ts de Flowin
 */

const BASE_PATH = "/api/v1/auth";

export async function login(data: LoginRequest): Promise<AuthResponse> {
  const response = await api.post<AuthResponse>(`${BASE_PATH}/login`, data);
  return response.data;
}

export async function register(data: RegisterRequest): Promise<AuthResponse> {
  const response = await api.post<AuthResponse>(`${BASE_PATH}/register`, data);
  return response.data;
}

export async function refreshToken(
  refreshToken: string,
): Promise<AuthResponse> {
  const response = await api.post<AuthResponse>(`${BASE_PATH}/refresh`, {
    refreshToken,
  });
  return response.data;
}

export async function logout(refreshToken: string): Promise<void> {
  await api.post(`${BASE_PATH}/logout`, { refreshToken });
}
