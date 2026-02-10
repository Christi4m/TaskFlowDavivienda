package com.davivienda.taskflow.infrastructure.web.controller;

import com.davivienda.taskflow.application.dto.request.CreateTaskRequest;
import com.davivienda.taskflow.application.dto.request.MoveTaskRequest;
import com.davivienda.taskflow.application.dto.request.UpdateTaskRequest;
import com.davivienda.taskflow.application.dto.response.TaskResponse;
import com.davivienda.taskflow.application.service.TaskService;
import com.davivienda.taskflow.infrastructure.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create new task")
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateTaskRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = taskService.createTask(projectId, request, userDetails.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List tasks in project")
    public ResponseEntity<List<TaskResponse>> getTasks(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = taskService.getTasksByProject(projectId, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{taskId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<TaskResponse> getTaskById(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = taskService.getTaskById(projectId, taskId, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{taskId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update task")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @Valid @RequestBody UpdateTaskRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = taskService.updateTask(projectId, taskId, request, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{taskId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete task (reporter or PROJECT_ADMIN)")
    public ResponseEntity<Void> deleteTask(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        taskService.deleteTask(projectId, taskId, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{taskId}/move")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Move task (drag and drop)")
    public ResponseEntity<TaskResponse> moveTask(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @Valid @RequestBody MoveTaskRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = taskService.moveTask(projectId, taskId, request, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.ok(response);
    }
}
