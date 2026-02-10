/**
 * Modelos de Proyecto
 * Alineados con ProjectResponse, ProjectMemberResponse del backend
 */

export type ProjectStatus = "ACTIVE" | "ARCHIVED";
export type ProjectRole = "PROJECT_ADMIN" | "PROJECT_MEMBER";

export interface Project {
  id: string; // UUID
  name: string;
  description: string;
  status: ProjectStatus;
  ownerId: string; // UUID
  createdAt: string;
  updatedAt: string;
}

export interface CreateProjectRequest {
  name: string;
  description: string;
}

export interface UpdateProjectRequest {
  name?: string;
  description?: string;
}

/** Estructura plana — coincide con ProjectMemberResponse del backend */
export interface ProjectMember {
  id: string; // UUID
  projectId: string;
  userId: string;
  userFullName: string;
  userEmail: string;
  role: ProjectRole;
  joinedAt: string;
}

export interface AddMemberRequest {
  userId: string; // UUID
  role: ProjectRole;
}
