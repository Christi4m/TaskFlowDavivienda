package com.davivienda.taskflow.application.service;

import com.davivienda.taskflow.application.dto.request.AddMemberRequest;
import com.davivienda.taskflow.application.dto.request.CreateProjectRequest;
import com.davivienda.taskflow.application.dto.request.UpdateProjectRequest;
import com.davivienda.taskflow.application.dto.response.ProjectMemberResponse;
import com.davivienda.taskflow.application.dto.response.ProjectResponse;
import com.davivienda.taskflow.domain.enums.GlobalRole;
import com.davivienda.taskflow.domain.enums.ProjectRole;
import com.davivienda.taskflow.domain.enums.ProjectStatus;
import com.davivienda.taskflow.domain.exception.DuplicateResourceException;
import com.davivienda.taskflow.domain.exception.ForbiddenException;
import com.davivienda.taskflow.domain.exception.ResourceNotFoundException;
import com.davivienda.taskflow.domain.model.BoardColumn;
import com.davivienda.taskflow.domain.model.Project;
import com.davivienda.taskflow.domain.model.ProjectMember;
import com.davivienda.taskflow.domain.port.out.BoardColumnRepositoryPort;
import com.davivienda.taskflow.domain.port.out.ProjectMemberRepositoryPort;
import com.davivienda.taskflow.domain.port.out.ProjectRepositoryPort;
import com.davivienda.taskflow.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepositoryPort projectRepository;
    private final ProjectMemberRepositoryPort memberRepository;
    private final BoardColumnRepositoryPort columnRepository;
    private final UserRepositoryPort userRepository;

    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request, UUID currentUserId) {
        var user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Create project
        var project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .status(ProjectStatus.ACTIVE)
                .ownerId(currentUserId)
                .createdAt(LocalDateTime.now())
                .build();

        var savedProject = projectRepository.save(project);

        // Add creator as PROJECT_ADMIN
        var membership = ProjectMember.builder()
                .projectId(savedProject.getId())
                .userId(currentUserId)
                .role(ProjectRole.PROJECT_ADMIN)
                .joinedAt(LocalDateTime.now())
                .build();
        memberRepository.save(membership);

        // Create default Kanban columns
        createDefaultColumns(savedProject.getId());

        return mapToResponse(savedProject);
    }

    public List<ProjectResponse> getProjectsByUser(UUID userId, GlobalRole userRole) {
        List<Project> projects;
        
        if (userRole == GlobalRole.ADMIN) {
            projects = projectRepository.findAll();
        } else {
            projects = projectRepository.findByUserId(userId);
        }

        return projects.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ProjectResponse getProjectById(UUID projectId, UUID currentUserId, GlobalRole userRole) {
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Check access
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.existsByProjectIdAndUserId(projectId, currentUserId)) {
            throw new ForbiddenException("Access denied to this project");
        }

        return mapToResponse(project);
    }

    @Transactional
    public ProjectResponse updateProject(UUID projectId, UpdateProjectRequest request, 
                                        UUID currentUserId, GlobalRole userRole) {
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Check permissions
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.hasRole(projectId, currentUserId, ProjectRole.PROJECT_ADMIN)) {
            throw new ForbiddenException("Only PROJECT_ADMIN can update project");
        }

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setUpdatedAt(LocalDateTime.now());

        var updated = projectRepository.save(project);
        return mapToResponse(updated);
    }

    @Transactional
    public void archiveProject(UUID projectId, UUID currentUserId, GlobalRole userRole) {
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Check permissions
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.hasRole(projectId, currentUserId, ProjectRole.PROJECT_ADMIN)) {
            throw new ForbiddenException("Only PROJECT_ADMIN can archive project");
        }

        project.setStatus(ProjectStatus.ARCHIVED);
        project.setUpdatedAt(LocalDateTime.now());
        projectRepository.save(project);
    }

    @Transactional
    public ProjectMemberResponse addMember(UUID projectId, AddMemberRequest request, 
                                          UUID currentUserId, GlobalRole userRole) {
        // Verify project exists
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Check permissions
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.hasRole(projectId, currentUserId, ProjectRole.PROJECT_ADMIN)) {
            throw new ForbiddenException("Only PROJECT_ADMIN can add members");
        }

        // Verify user exists
        var user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Check if already member
        if (memberRepository.existsByProjectIdAndUserId(projectId, request.getUserId())) {
            throw new DuplicateResourceException("User is already a member of this project");
        }

        var member = ProjectMember.builder()
                .projectId(projectId)
                .userId(request.getUserId())
                .role(request.getRole())
                .joinedAt(LocalDateTime.now())
                .build();

        var saved = memberRepository.save(member);
        return mapToMemberResponse(saved, user.getFullName(), user.getEmail());
    }

    public List<ProjectMemberResponse> getMembers(UUID projectId, UUID currentUserId, GlobalRole userRole) {
        // Verify project exists and user has access
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.existsByProjectIdAndUserId(projectId, currentUserId)) {
            throw new ForbiddenException("Access denied to this project");
        }

        var members = memberRepository.findByProjectId(projectId);

        return members.stream()
                .map(member -> {
                    var user = userRepository.findById(member.getUserId())
                            .orElse(null);
                    if (user == null) {
                        return mapToMemberResponse(member, "Unknown", "unknown@email.com");
                    }
                    return mapToMemberResponse(member, user.getFullName(), user.getEmail());
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void removeMember(UUID projectId, UUID memberId, UUID currentUserId, GlobalRole userRole) {
        // Check permissions
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.hasRole(projectId, currentUserId, ProjectRole.PROJECT_ADMIN)) {
            throw new ForbiddenException("Only PROJECT_ADMIN can remove members");
        }

        memberRepository.delete(memberId);
    }

    private void createDefaultColumns(UUID projectId) {
        List<String[]> defaultColumns = Arrays.asList(
                new String[]{"To Do", "#6B7280"},
                new String[]{"In Progress", "#3B82F6"},
                new String[]{"In Review", "#F59E0B"},
                new String[]{"Done", "#10B981"}
        );

        int position = 0;
        for (String[] columnData : defaultColumns) {
            var column = BoardColumn.builder()
                    .projectId(projectId)
                    .name(columnData[0])
                    .position(position++)
                    .color(columnData[1])
                    .build();
            columnRepository.save(column);
        }
    }

    private ProjectResponse mapToResponse(Project project) {
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus())
                .ownerId(project.getOwnerId())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }

    private ProjectMemberResponse mapToMemberResponse(ProjectMember member, String fullName, String email) {
        return ProjectMemberResponse.builder()
                .id(member.getId())
                .projectId(member.getProjectId())
                .userId(member.getUserId())
                .userFullName(fullName)
                .userEmail(email)
                .role(member.getRole())
                .joinedAt(member.getJoinedAt())
                .build();
    }
}
