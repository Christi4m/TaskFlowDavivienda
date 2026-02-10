import { api } from "./config";
import type {
  Project,
  CreateProjectRequest,
  UpdateProjectRequest,
  ProjectMember,
  AddMemberRequest,
} from "../models";

/**
 * Servicio de proyectos
 * CRUD completo + miembros — alineado con ProjectController del backend
 */

const BASE_PATH = "/api/v1/projects";

/* ── Proyectos ─────────────────────────── */

export async function getProjects(): Promise<Project[]> {
  const { data } = await api.get<Project[]>(BASE_PATH);
  return data;
}

export async function getProjectById(id: string): Promise<Project> {
  const { data } = await api.get<Project>(`${BASE_PATH}/${id}`);
  return data;
}

export async function createProject(
  body: CreateProjectRequest,
): Promise<Project> {
  const { data } = await api.post<Project>(BASE_PATH, body);
  return data;
}

export async function updateProject(
  id: string,
  body: UpdateProjectRequest,
): Promise<Project> {
  const { data } = await api.put<Project>(`${BASE_PATH}/${id}`, body);
  return data;
}

/** Backend usa DELETE (no PATCH /archive) */
export async function archiveProject(id: string): Promise<void> {
  await api.delete(`${BASE_PATH}/${id}`);
}

/* ── Miembros ─────────────────────────── */

export async function getMembers(projectId: string): Promise<ProjectMember[]> {
  const { data } = await api.get<ProjectMember[]>(
    `${BASE_PATH}/${projectId}/members`,
  );
  return data;
}

export async function addMember(
  projectId: string,
  body: AddMemberRequest,
): Promise<ProjectMember> {
  const { data } = await api.post<ProjectMember>(
    `${BASE_PATH}/${projectId}/members`,
    body,
  );
  return data;
}

export async function removeMember(
  projectId: string,
  memberId: string,
): Promise<void> {
  await api.delete(`${BASE_PATH}/${projectId}/members/${memberId}`);
}
