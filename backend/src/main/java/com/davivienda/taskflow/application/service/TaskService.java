package com.davivienda.taskflow.application.service;

import com.davivienda.taskflow.application.dto.request.CreateTaskRequest;
import com.davivienda.taskflow.application.dto.request.MoveTaskRequest;
import com.davivienda.taskflow.application.dto.request.UpdateTaskRequest;
import com.davivienda.taskflow.application.dto.response.TaskResponse;
import com.davivienda.taskflow.domain.enums.GlobalRole;
import com.davivienda.taskflow.domain.enums.ProjectRole;
import com.davivienda.taskflow.domain.exception.ForbiddenException;
import com.davivienda.taskflow.domain.exception.ResourceNotFoundException;
import com.davivienda.taskflow.domain.model.Task;
import com.davivienda.taskflow.domain.port.out.BoardColumnRepositoryPort;
import com.davivienda.taskflow.domain.port.out.ProjectMemberRepositoryPort;
import com.davivienda.taskflow.domain.port.out.ProjectRepositoryPort;
import com.davivienda.taskflow.domain.port.out.TaskRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final ProjectMemberRepositoryPort memberRepository;
    private final BoardColumnRepositoryPort columnRepository;

    @Transactional
    public TaskResponse createTask(UUID projectId, CreateTaskRequest request, UUID currentUserId) {
        // Verify project exists
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Verify user is member
        if (!memberRepository.existsByProjectIdAndUserId(projectId, currentUserId)) {
            throw new ForbiddenException("Only project members can create tasks");
        }

        // Get or use first column as default
        UUID columnId = request.getColumnId();
        if (columnId == null) {
            var columns = columnRepository.findByProjectIdOrderByPosition(projectId);
            if (columns.isEmpty()) {
                throw new ResourceNotFoundException("No columns found in project");
            }
            columnId = columns.get(0).getId();
        }

        // Verify column exists
        columnRepository.findById(columnId)
                .orElseThrow(() -> new ResourceNotFoundException("Column not found"));

        // Get next position in column
        var tasksInColumn = taskRepository.findByColumnIdOrderByPosition(columnId);
        int nextPosition = tasksInColumn.size();

        var task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .columnId(columnId)
                .position(nextPosition)
                .dueDate(request.getDueDate())
                .assigneeId(request.getAssigneeId())
                .reporterId(currentUserId)
                .projectId(projectId)
                .createdAt(LocalDateTime.now())
                .build();

        var saved = taskRepository.save(task);
        return mapToResponse(saved);
    }

    public List<TaskResponse> getTasksByProject(UUID projectId, UUID currentUserId, GlobalRole userRole) {
        // Verify access
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.existsByProjectIdAndUserId(projectId, currentUserId)) {
            throw new ForbiddenException("Access denied to this project");
        }

        var tasks = taskRepository.findByProjectId(projectId);
        return tasks.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public TaskResponse getTaskById(UUID projectId, UUID taskId, UUID currentUserId, GlobalRole userRole) {
        var task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        if (!task.getProjectId().equals(projectId)) {
            throw new ResourceNotFoundException("Task not found in this project");
        }

        // Verify access
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.existsByProjectIdAndUserId(projectId, currentUserId)) {
            throw new ForbiddenException("Access denied to this project");
        }

        return mapToResponse(task);
    }

    @Transactional
    public TaskResponse updateTask(UUID projectId, UUID taskId, UpdateTaskRequest request, 
                                   UUID currentUserId, GlobalRole userRole) {
        var task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        if (!task.getProjectId().equals(projectId)) {
            throw new ResourceNotFoundException("Task not found in this project");
        }

        // Verify access
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.existsByProjectIdAndUserId(projectId, currentUserId)) {
            throw new ForbiddenException("Access denied to this project");
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setAssigneeId(request.getAssigneeId());
        task.setDueDate(request.getDueDate());
        task.setUpdatedAt(LocalDateTime.now());

        var updated = taskRepository.save(task);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteTask(UUID projectId, UUID taskId, UUID currentUserId, GlobalRole userRole) {
        var task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        if (!task.getProjectId().equals(projectId)) {
            throw new ResourceNotFoundException("Task not found in this project");
        }

        // Only reporter, PROJECT_ADMIN or ADMIN can delete
        boolean isReporter = task.getReporterId().equals(currentUserId);
        boolean isProjectAdmin = memberRepository.hasRole(projectId, currentUserId, ProjectRole.PROJECT_ADMIN);
        boolean isGlobalAdmin = userRole == GlobalRole.ADMIN;

        if (!isReporter && !isProjectAdmin && !isGlobalAdmin) {
            throw new ForbiddenException("Only reporter or PROJECT_ADMIN can delete task");
        }

        taskRepository.delete(taskId);
    }

    @Transactional
    public TaskResponse moveTask(UUID projectId, UUID taskId, MoveTaskRequest request, 
                                UUID currentUserId, GlobalRole userRole) {
        var task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        if (!task.getProjectId().equals(projectId)) {
            throw new ResourceNotFoundException("Task not found in this project");
        }

        // Verify access
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.existsByProjectIdAndUserId(projectId, currentUserId)) {
            throw new ForbiddenException("Access denied to this project");
        }

        // Verify target column exists and belongs to same project
        var targetColumn = columnRepository.findById(request.getTargetColumnId())
                .orElseThrow(() -> new ResourceNotFoundException("Target column not found"));

        if (!targetColumn.getProjectId().equals(projectId)) {
            throw new ForbiddenException("Target column does not belong to this project");
        }

        UUID oldColumnId = task.getColumnId();
        UUID newColumnId = request.getTargetColumnId();
        int newPosition = request.getNewPosition();

        if (oldColumnId.equals(newColumnId)) {
            // Same column, reorder
            reorderTasksInColumn(oldColumnId, task, newPosition);
        } else {
            // Different column, move
            moveTaskToColumn(task, oldColumnId, newColumnId, newPosition);
        }

        task.setColumnId(newColumnId);
        task.setPosition(newPosition);
        task.setUpdatedAt(LocalDateTime.now());

        var updated = taskRepository.save(task);
        return mapToResponse(updated);
    }

    private void reorderTasksInColumn(UUID columnId, Task movingTask, int newPosition) {
        var tasks = taskRepository.findByColumnIdOrderByPosition(columnId);
        int oldPosition = movingTask.getPosition();

        for (Task task : tasks) {
            if (task.getId().equals(movingTask.getId())) {
                continue;
            }

            if (oldPosition < newPosition) {
                // Moving down
                if (task.getPosition() > oldPosition && task.getPosition() <= newPosition) {
                    task.setPosition(task.getPosition() - 1);
                }
            } else {
                // Moving up
                if (task.getPosition() >= newPosition && task.getPosition() < oldPosition) {
                    task.setPosition(task.getPosition() + 1);
                }
            }
        }

        taskRepository.saveAll(tasks);
    }

    private void moveTaskToColumn(Task movingTask, UUID oldColumnId, UUID newColumnId, int newPosition) {
        // Shift tasks in old column
        var oldColumnTasks = taskRepository.findByColumnIdOrderByPosition(oldColumnId);
        for (Task task : oldColumnTasks) {
            if (!task.getId().equals(movingTask.getId()) && task.getPosition() > movingTask.getPosition()) {
                task.setPosition(task.getPosition() - 1);
            }
        }
        taskRepository.saveAll(oldColumnTasks);

        // Shift tasks in new column
        var newColumnTasks = taskRepository.findByColumnIdOrderByPosition(newColumnId);
        for (Task task : newColumnTasks) {
            if (task.getPosition() >= newPosition) {
                task.setPosition(task.getPosition() + 1);
            }
        }
        taskRepository.saveAll(newColumnTasks);
    }

    private TaskResponse mapToResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .priority(task.getPriority())
                .columnId(task.getColumnId())
                .position(task.getPosition())
                .dueDate(task.getDueDate())
                .assigneeId(task.getAssigneeId())
                .reporterId(task.getReporterId())
                .projectId(task.getProjectId())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
