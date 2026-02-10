import { api } from "./config";
import type {
  Task,
  CreateTaskRequest,
  UpdateTaskRequest,
  MoveTaskRequest,
  BoardColumn,
} from "../models";

/**
 * Servicio de tareas y columnas
 * Alineado con TaskController y BoardColumnController del backend
 */

function basePath(projectId: string): string {
  return `/api/v1/projects/${projectId}/tasks`;
}

function columnBasePath(projectId: string): string {
  return `/api/v1/projects/${projectId}/columns`;
}

/* ── Tareas ─────────────────────────── */

export async function getTasks(projectId: string): Promise<Task[]> {
  const { data } = await api.get<Task[]>(basePath(projectId));
  return data;
}

export async function getTaskById(
  projectId: string,
  taskId: string,
): Promise<Task> {
  const { data } = await api.get<Task>(`${basePath(projectId)}/${taskId}`);
  return data;
}

export async function createTask(
  projectId: string,
  body: CreateTaskRequest,
): Promise<Task> {
  const { data } = await api.post<Task>(basePath(projectId), body);
  return data;
}

export async function updateTask(
  projectId: string,
  taskId: string,
  body: UpdateTaskRequest,
): Promise<Task> {
  const { data } = await api.put<Task>(
    `${basePath(projectId)}/${taskId}`,
    body,
  );
  return data;
}

export async function moveTask(
  projectId: string,
  taskId: string,
  body: MoveTaskRequest,
): Promise<Task> {
  const { data } = await api.patch<Task>(
    `${basePath(projectId)}/${taskId}/move`,
    body,
  );
  return data;
}

export async function deleteTask(
  projectId: string,
  taskId: string,
): Promise<void> {
  await api.delete(`${basePath(projectId)}/${taskId}`);
}

/* ── Columnas del tablero ─────────────── */

export async function getColumns(projectId: string): Promise<BoardColumn[]> {
  const { data } = await api.get<BoardColumn[]>(columnBasePath(projectId));
  return data;
}

export async function createColumn(
  projectId: string,
  body: { name: string; color?: string },
): Promise<BoardColumn> {
  const { data } = await api.post<BoardColumn>(columnBasePath(projectId), body);
  return data;
}

export async function updateColumn(
  projectId: string,
  columnId: string,
  body: { name: string; color?: string },
): Promise<BoardColumn> {
  const { data } = await api.put<BoardColumn>(
    `${columnBasePath(projectId)}/${columnId}`,
    body,
  );
  return data;
}

export async function deleteColumn(
  projectId: string,
  columnId: string,
): Promise<void> {
  await api.delete(`${columnBasePath(projectId)}/${columnId}`);
}
