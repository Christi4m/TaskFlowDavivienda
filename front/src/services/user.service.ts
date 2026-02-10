import { api } from "./config";
import type { UserSearchResult } from "../models";

/**
 * Servicio de usuarios
 * Búsqueda — alineado con UserController del backend
 */

const BASE_PATH = "/api/v1/users";

export async function searchUsers(query: string): Promise<UserSearchResult[]> {
  if (!query || query.trim().length < 2) return [];
  const { data } = await api.get<UserSearchResult[]>(`${BASE_PATH}/search`, {
    params: { q: query.trim() },
  });
  return data;
}
