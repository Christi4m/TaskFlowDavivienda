/**
 * Modelos de Tarea
 * Alineados con TaskResponse y DTOs del backend
 */

export type TaskPriority = "LOW" | "MEDIUM" | "HIGH" | "URGENT" | "CRITICAL";

export interface Task {
  id: string; // UUID
  title: string;
  description: string;
  priority: TaskPriority;
  columnId: string; // UUID — columna del tablero
  position: number;
  projectId: string;
  assigneeId: string | null;
  reporterId: string;
  dueDate: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CreateTaskRequest {
  title: string;
  description?: string;
  priority: TaskPriority;
  columnId?: string;
  assigneeId?: string;
  dueDate?: string;
}

export interface UpdateTaskRequest {
  title: string;
  description?: string;
  priority: TaskPriority;
  assigneeId?: string | null;
  dueDate?: string | null;
}

export interface MoveTaskRequest {
  targetColumnId: string;
  newPosition: number;
}

/** Columna del tablero Kanban — coincide con BoardColumnResponse */
export interface BoardColumn {
  id: string; // UUID
  projectId: string;
  name: string;
  position: number;
  color: string;
}
