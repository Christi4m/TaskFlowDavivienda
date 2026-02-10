/**
 * Modelos de Usuario
 * Alineados con UserResponse del backend
 */

export interface UserSearchResult {
  id: string; // UUID
  firstName: string;
  lastName: string;
  email: string;
  role: string;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}
