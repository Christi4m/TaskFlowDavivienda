/**
 * Modelos UI reutilizables
 * Equivalente a models/ui.model.ts de Flowin
 */

export interface Option<T = string> {
  value: T;
  label: string;
}

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface ApiError {
  status: number;
  message: string;
  errors?: Record<string, string>;
}

/** Rutas de la app */
export const ROUTES = {
  LOGIN: "/(auth)/login",
  REGISTER: "/(auth)/register",
  PROJECTS: "/(app)/(tabs)/projects",
  KANBAN: "/(app)/project/[id]/kanban",
  PROFILE: "/(app)/(tabs)/profile",
} as const;
