package com.davivienda.taskflow.domain.port.out;

import com.davivienda.taskflow.domain.enums.ProjectRole;
import com.davivienda.taskflow.domain.model.ProjectMember;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectMemberRepositoryPort {
    ProjectMember save(ProjectMember member);
    Optional<ProjectMember> findByProjectIdAndUserId(UUID projectId, UUID userId);
    List<ProjectMember> findByProjectId(UUID projectId);
    List<ProjectMember> findByUserId(UUID userId);
    boolean existsByProjectIdAndUserId(UUID projectId, UUID userId);
    boolean hasRole(UUID projectId, UUID userId, ProjectRole role);
    void delete(UUID id);
}
