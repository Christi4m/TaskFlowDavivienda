/**
 * Modelos de autenticación
 * Alineados con los DTOs del backend Spring Boot
 */

export type GlobalRole = "ADMIN" | "MEMBER";

export interface SessionUser {
  id: string; // UUID
  email: string;
  fullName: string;
  role: GlobalRole;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
}

export interface AuthTokens {
  accessToken: string;
  refreshToken: string;
}

/** Coincide con AuthResponse del backend */
export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  user: {
    id: string;
    firstName: string;
    lastName: string;
    email: string;
    role: GlobalRole;
  };
}

/**
 * JWT del backend solo incluye:
 *  sub = email, authorities = ["ROLE_ADMIN"|"ROLE_MEMBER"], type = "access"
 * No contiene email, fullName ni role como claims independientes.
 */
export interface JwtPayload {
  sub: string; // email del usuario
  authorities: string[]; // e.g. ["ROLE_ADMIN"]
  type: string;
  iss: string;
  iat: number;
  exp: number;
}

/** Tipo legado — mantiene retro-compatibilidad con useAuth().hasRole */
export type UserRole = GlobalRole;
