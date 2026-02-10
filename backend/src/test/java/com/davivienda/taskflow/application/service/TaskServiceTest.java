package com.davivienda.taskflow.application.service;

import com.davivienda.taskflow.application.dto.request.CreateTaskRequest;
import com.davivienda.taskflow.application.dto.request.MoveTaskRequest;
import com.davivienda.taskflow.application.dto.request.UpdateTaskRequest;
import com.davivienda.taskflow.application.dto.response.TaskResponse;
import com.davivienda.taskflow.domain.enums.GlobalRole;
import com.davivienda.taskflow.domain.enums.ProjectRole;
import com.davivienda.taskflow.domain.enums.TaskPriority;
import com.davivienda.taskflow.domain.exception.ForbiddenException;
import com.davivienda.taskflow.domain.exception.ResourceNotFoundException;
import com.davivienda.taskflow.domain.model.BoardColumn;
import com.davivienda.taskflow.domain.model.Project;
import com.davivienda.taskflow.domain.model.Task;
import com.davivienda.taskflow.domain.port.out.BoardColumnRepositoryPort;
import com.davivienda.taskflow.domain.port.out.ProjectMemberRepositoryPort;
import com.davivienda.taskflow.domain.port.out.ProjectRepositoryPort;
import com.davivienda.taskflow.domain.port.out.TaskRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TaskService Unit Tests")
class TaskServiceTest {

    @Mock
    private TaskRepositoryPort taskRepository;

    @Mock
    private ProjectRepositoryPort projectRepository;

    @Mock
    private ProjectMemberRepositoryPort memberRepository;

    @Mock
    private BoardColumnRepositoryPort columnRepository;

    @InjectMocks
    private TaskService taskService;

    private UUID userId;
    private UUID projectId;
    private UUID columnId;
    private UUID taskId;
    private Project testProject;
    private BoardColumn testColumn;
    private Task testTask;
    private CreateTaskRequest createRequest;
    private UpdateTaskRequest updateRequest;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        projectId = UUID.randomUUID();
        columnId = UUID.randomUUID();
        taskId = UUID.randomUUID();

        testProject = Project.builder()
                .id(projectId)
                .name("Test Project")
                .build();

        testColumn = BoardColumn.builder()
                .id(columnId)
                .projectId(projectId)
                .name("To Do")
                .position(0)
                .build();

        testTask = Task.builder()
                .id(taskId)
                .title("Test Task")
                .description("Task description")
                .priority(TaskPriority.MEDIUM)
                .columnId(columnId)
                .position(0)
                .reporterId(userId)
                .projectId(projectId)
                .createdAt(LocalDateTime.now())
                .build();

        createRequest = CreateTaskRequest.builder()
                .title("New Task")
                .description("New task description")
                .priority(TaskPriority.HIGH)
                .columnId(columnId)
                .dueDate(LocalDateTime.now().plusDays(7))
                .build();

        updateRequest = UpdateTaskRequest.builder()
                .title("Updated Task")
                .description("Updated description")
                .priority(TaskPriority.LOW)
                .build();
    }

    @Nested
    @DisplayName("Create Task Tests")
    class CreateTaskTests {

        @Test
        @DisplayName("Should successfully create task with specified column")
        void shouldCreateTaskSuccessfully() {
            // Given
            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);
            when(columnRepository.findById(columnId)).thenReturn(Optional.of(testColumn));
            when(taskRepository.findByColumnIdOrderByPosition(columnId)).thenReturn(Arrays.asList());
            when(taskRepository.save(any(Task.class))).thenReturn(testTask);

            // When
            TaskResponse response = taskService.createTask(projectId, createRequest, userId);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getTitle()).isEqualTo(testTask.getTitle());
            assertThat(response.getReporterId()).isEqualTo(userId);
            assertThat(response.getPosition()).isEqualTo(0);

            verify(taskRepository).save(argThat(task ->
                    task.getReporterId().equals(userId) &&
                    task.getColumnId().equals(columnId) &&
                    task.getProjectId().equals(projectId)
            ));
        }

        @Test
        @DisplayName("Should use first column when columnId not specified")
        void shouldUseFirstColumnWhenNotSpecified() {
            // Given
            CreateTaskRequest requestWithoutColumn = CreateTaskRequest.builder()
                    .title("New Task")
                    .description("Description")
                    .priority(TaskPriority.MEDIUM)
                    .build();

            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);
            when(columnRepository.findByProjectIdOrderByPosition(projectId))
                    .thenReturn(Arrays.asList(testColumn));
            when(columnRepository.findById(testColumn.getId())).thenReturn(Optional.of(testColumn));
            when(taskRepository.findByColumnIdOrderByPosition(columnId)).thenReturn(Arrays.asList());
            when(taskRepository.save(any(Task.class))).thenReturn(testTask);

            // When
            TaskResponse response = taskService.createTask(projectId, requestWithoutColumn, userId);

            // Then
            assertThat(response).isNotNull();
            verify(columnRepository).findByProjectIdOrderByPosition(projectId);
            verify(taskRepository).save(argThat(task -> task.getColumnId().equals(testColumn.getId())));
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when project not found")
        void shouldThrowExceptionWhenProjectNotFound() {
            // Given
            when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> taskService.createTask(projectId, createRequest, userId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Project not found");

            verify(taskRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw ForbiddenException when user not project member")
        void shouldThrowExceptionWhenUserNotMember() {
            // Given
            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> taskService.createTask(projectId, createRequest, userId))
                    .isInstanceOf(ForbiddenException.class)
                    .hasMessage("Only project members can create tasks");

            verify(taskRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should calculate next position in column correctly")
        void shouldCalculateNextPosition() {
            // Given
            List<Task> existingTasks = Arrays.asList(
                    Task.builder().id(UUID.randomUUID()).position(0).columnId(columnId).build(),
                    Task.builder().id(UUID.randomUUID()).position(1).columnId(columnId).build()
            );

            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);
            when(columnRepository.findById(columnId)).thenReturn(Optional.of(testColumn));
            when(taskRepository.findByColumnIdOrderByPosition(columnId)).thenReturn(existingTasks);
            when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

            // When
            taskService.createTask(projectId, createRequest, userId);

            // Then
            verify(taskRepository).save(argThat(task -> task.getPosition() == 2));
        }
    }

    @Nested
    @DisplayName("Get Tasks Tests")
    class GetTasksTests {

        @Test
        @DisplayName("Should return all project tasks for member")
        void shouldReturnAllTasksForMember() {
            // Given
            List<Task> tasks = Arrays.asList(testTask,
                    Task.builder()
                            .id(UUID.randomUUID())
                            .title("Task 2")
                            .projectId(projectId)
                            .columnId(columnId)
                            .build()
            );

            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);
            when(taskRepository.findByProjectId(projectId)).thenReturn(tasks);

            // When
            List<TaskResponse> response = taskService.getTasksByProject(projectId, userId, GlobalRole.MEMBER);

            // Then
            assertThat(response).hasSize(2);
            verify(taskRepository).findByProjectId(projectId);
        }

        @Test
        @DisplayName("Should return tasks for ADMIN without membership check")
        void shouldReturnTasksForAdmin() {
            // Given
            when(taskRepository.findByProjectId(projectId)).thenReturn(Arrays.asList(testTask));

            // When
            List<TaskResponse> response = taskService.getTasksByProject(projectId, userId, GlobalRole.ADMIN);

            // Then
            assertThat(response).hasSize(1);
            verify(memberRepository, never()).existsByProjectIdAndUserId(any(), any());
            verify(taskRepository).findByProjectId(projectId);
        }

        @Test
        @DisplayName("Should throw ForbiddenException when non-member tries to get tasks")
        void shouldThrowExceptionWhenNonMemberTriesToGetTasks() {
            // Given
            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> taskService.getTasksByProject(projectId, userId, GlobalRole.MEMBER))
                    .isInstanceOf(ForbiddenException.class)
                    .hasMessage("Access denied to this project");

            verify(taskRepository, never()).findByProjectId(any());
        }
    }

    @Nested
    @DisplayName("Get Task By ID Tests")
    class GetTaskByIdTests {

        @Test
        @DisplayName("Should return task when user is member")
        void shouldReturnTaskWhenUserIsMember() {
            // Given
            when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);

            // When
            TaskResponse response = taskService.getTaskById(projectId, taskId, userId, GlobalRole.MEMBER);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getId()).isEqualTo(taskId);
            assertThat(response.getTitle()).isEqualTo(testTask.getTitle());
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when task not found")
        void shouldThrowExceptionWhenTaskNotFound() {
            // Given
            when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> taskService.getTaskById(projectId, taskId, userId, GlobalRole.MEMBER))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Task not found");

            verify(memberRepository, never()).existsByProjectIdAndUserId(any(), any());
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when task belongs to different project")
        void shouldThrowExceptionWhenTaskInDifferentProject() {
            // Given
            Task taskFromDifferentProject = Task.builder()
                    .id(taskId)
                    .title("Task")
                    .projectId(UUID.randomUUID())
                    .columnId(columnId)
                    .build();

            when(taskRepository.findById(taskId)).thenReturn(Optional.of(taskFromDifferentProject));

            // When & Then
            assertThatThrownBy(() -> taskService.getTaskById(projectId, taskId, userId, GlobalRole.MEMBER))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Task not found in this project");

            verify(memberRepository, never()).existsByProjectIdAndUserId(any(), any());
        }
    }

    @Nested
    @DisplayName("Update Task Tests")
    class UpdateTaskTests {

        @Test
        @DisplayName("Should successfully update task")
        void shouldUpdateTaskSuccessfully() {
            // Given
            when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);
            
            Task updatedTask = Task.builder()
                    .id(taskId)
                    .title(updateRequest.getTitle())
                    .description(updateRequest.getDescription())
                    .priority(updateRequest.getPriority())
                    .columnId(columnId)
                    .projectId(projectId)
                    .reporterId(userId)
                    .createdAt(testTask.getCreatedAt())
                    .updatedAt(LocalDateTime.now())
                    .build();
            
            when(taskRepository.save(any(Task.class))).thenReturn(updatedTask);

            // When
            TaskResponse response = taskService.updateTask(projectId, taskId, updateRequest, userId, GlobalRole.MEMBER);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getTitle()).isEqualTo(updateRequest.getTitle());
            assertThat(response.getDescription()).isEqualTo(updateRequest.getDescription());
            assertThat(response.getPriority()).isEqualTo(updateRequest.getPriority());

            verify(taskRepository).save(any(Task.class));
        }

        @Test
        @DisplayName("Should throw ForbiddenException when non-member tries to update")
        void shouldThrowExceptionWhenNonMemberTriesToUpdate() {
            // Given
            when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> taskService.updateTask(projectId, taskId, updateRequest, userId, GlobalRole.MEMBER))
                    .isInstanceOf(ForbiddenException.class)
                    .hasMessage("Access denied to this project");

            verify(taskRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Delete Task Tests")
    class DeleteTaskTests {

        @Test
        @DisplayName("Should successfully delete task as reporter")
        void shouldDeleteTaskAsReporter() {
            // Given
            when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
            
            // When
            taskService.deleteTask(projectId, taskId, userId, GlobalRole.MEMBER);

            // Then
            verify(taskRepository).delete(taskId);
        }

        @Test
        @DisplayName("Should successfully delete task as PROJECT_ADMIN")
        void shouldDeleteTaskAsProjectAdmin() {
            // Given
            UUID adminUserId = UUID.randomUUID();
            when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
            when(memberRepository.hasRole(projectId, adminUserId, ProjectRole.PROJECT_ADMIN)).thenReturn(true);

            // When
            taskService.deleteTask(projectId, taskId, adminUserId, GlobalRole.MEMBER);

            // Then
            verify(taskRepository).delete(taskId);
        }

        @Test
        @DisplayName("Should successfully delete task as ADMIN")
        void shouldDeleteTaskAsGlobalAdmin() {
            // Given
            UUID adminUserId = UUID.randomUUID();
            when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));

            // When
            taskService.deleteTask(projectId, taskId, adminUserId, GlobalRole.ADMIN);

            // Then
            verify(taskRepository).delete(taskId);
        }

        @Test
        @DisplayName("Should throw ForbiddenException when non-authorized user tries to delete")
        void shouldThrowExceptionWhenUnauthorizedUserTriesToDelete() {
            // Given
            UUID otherUserId = UUID.randomUUID();
            when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
            when(memberRepository.hasRole(projectId, otherUserId, ProjectRole.PROJECT_ADMIN)).thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> taskService.deleteTask(projectId, taskId, otherUserId, GlobalRole.MEMBER))
                    .isInstanceOf(ForbiddenException.class)
                    .hasMessage("Only reporter or PROJECT_ADMIN can delete task");

            verify(taskRepository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("Move Task Tests")
    class MoveTaskTests {

        @Test
        @DisplayName("Should successfully move task to different column")
        void shouldMoveTaskToDifferentColumn() {
            // Given
            UUID targetColumnId = UUID.randomUUID();
            BoardColumn targetColumn = BoardColumn.builder()
                    .id(targetColumnId)
                    .projectId(projectId)
                    .name("In Progress")
                    .position(1)
                    .build();

            MoveTaskRequest moveRequest = MoveTaskRequest.builder()
                    .targetColumnId(targetColumnId)
                    .newPosition(0)
                    .build();

            when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);
            when(columnRepository.findById(targetColumnId)).thenReturn(Optional.of(targetColumn));
            when(taskRepository.findByColumnIdOrderByPosition(columnId)).thenReturn(Arrays.asList(testTask));
            when(taskRepository.findByColumnIdOrderByPosition(targetColumnId)).thenReturn(Arrays.asList());
            when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

            // When
            TaskResponse response = taskService.moveTask(projectId, taskId, moveRequest, userId, GlobalRole.MEMBER);

            // Then
            assertThat(response).isNotNull();
            verify(taskRepository).save(argThat(task ->
                    task.getColumnId().equals(targetColumnId) &&
                    task.getPosition() == 0
            ));
            verify(taskRepository, times(2)).saveAll(any());
        }

        @Test
        @DisplayName("Should reorder task within same column")
        void shouldReorderTaskWithinSameColumn() {
            // Given
            Task task1 = Task.builder().id(UUID.randomUUID()).position(0).columnId(columnId).projectId(projectId).build();
            Task task2 = Task.builder().id(taskId).position(1).columnId(columnId).projectId(projectId).build();
            Task task3 = Task.builder().id(UUID.randomUUID()).position(2).columnId(columnId).projectId(projectId).build();

            MoveTaskRequest moveRequest = MoveTaskRequest.builder()
                    .targetColumnId(columnId)
                    .newPosition(2)
                    .build();

            when(taskRepository.findById(taskId)).thenReturn(Optional.of(task2));
            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);
            when(columnRepository.findById(columnId)).thenReturn(Optional.of(testColumn));
            when(taskRepository.findByColumnIdOrderByPosition(columnId))
                    .thenReturn(Arrays.asList(task1, task2, task3));
            when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

            // When
            taskService.moveTask(projectId, taskId, moveRequest, userId, GlobalRole.MEMBER);

            // Then
            verify(taskRepository).saveAll(any());
            verify(taskRepository).save(argThat(task -> task.getPosition() == 2));
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when target column not found")
        void shouldThrowExceptionWhenTargetColumnNotFound() {
            // Given
            UUID targetColumnId = UUID.randomUUID();
            MoveTaskRequest moveRequest = MoveTaskRequest.builder()
                    .targetColumnId(targetColumnId)
                    .newPosition(0)
                    .build();

            when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);
            when(columnRepository.findById(targetColumnId)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> taskService.moveTask(projectId, taskId, moveRequest, userId, GlobalRole.MEMBER))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Target column not found");

            verify(taskRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw ForbiddenException when target column belongs to different project")
        void shouldThrowExceptionWhenTargetColumnInDifferentProject() {
            // Given
            UUID targetColumnId = UUID.randomUUID();
            BoardColumn differentProjectColumn = BoardColumn.builder()
                    .id(targetColumnId)
                    .projectId(UUID.randomUUID())
                    .name("Column")
                    .build();

            MoveTaskRequest moveRequest = MoveTaskRequest.builder()
                    .targetColumnId(targetColumnId)
                    .newPosition(0)
                    .build();

            when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);
            when(columnRepository.findById(targetColumnId)).thenReturn(Optional.of(differentProjectColumn));

            // When & Then
            assertThatThrownBy(() -> taskService.moveTask(projectId, taskId, moveRequest, userId, GlobalRole.MEMBER))
                    .isInstanceOf(ForbiddenException.class)
                    .hasMessage("Target column does not belong to this project");

            verify(taskRepository, never()).save(any());
        }
    }
}
