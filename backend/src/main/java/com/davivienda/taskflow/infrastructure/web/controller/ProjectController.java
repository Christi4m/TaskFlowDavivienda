package com.davivienda.taskflow.infrastructure.web.controller;

import com.davivienda.taskflow.application.dto.request.AddMemberRequest;
import com.davivienda.taskflow.application.dto.request.CreateProjectRequest;
import com.davivienda.taskflow.application.dto.request.UpdateProjectRequest;
import com.davivienda.taskflow.application.dto.response.ProjectMemberResponse;
import com.davivienda.taskflow.application.dto.response.ProjectResponse;
import com.davivienda.taskflow.application.service.ProjectService;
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
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
@Tag(name = "Projects", description = "Project management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create new project")
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = projectService.createProject(request, userDetails.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List user's projects")
    public ResponseEntity<List<ProjectResponse>> getProjects(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = projectService.getProjectsByUser(userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{projectId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get project by ID")
    public ResponseEntity<ProjectResponse> getProjectById(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = projectService.getProjectById(projectId, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{projectId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update project (PROJECT_ADMIN only)")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable UUID projectId,
            @Valid @RequestBody UpdateProjectRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = projectService.updateProject(projectId, request, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{projectId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Archive project (PROJECT_ADMIN only)")
    public ResponseEntity<Void> archiveProject(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        projectService.archiveProject(projectId, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/members")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get project members")
    public ResponseEntity<List<ProjectMemberResponse>> getMembers(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = projectService.getMembers(projectId, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{projectId}/members")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Add member to project (PROJECT_ADMIN only)")
    public ResponseEntity<ProjectMemberResponse> addMember(
            @PathVariable UUID projectId,
            @Valid @RequestBody AddMemberRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = projectService.addMember(projectId, request, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{projectId}/members/{memberId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Remove member from project (PROJECT_ADMIN only)")
    public ResponseEntity<Void> removeMember(
            @PathVariable UUID projectId,
            @PathVariable UUID memberId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        projectService.removeMember(projectId, memberId, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.noContent().build();
    }
}
