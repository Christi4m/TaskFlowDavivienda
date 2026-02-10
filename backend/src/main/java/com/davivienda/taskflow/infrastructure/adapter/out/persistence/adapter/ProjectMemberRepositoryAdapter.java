package com.davivienda.taskflow.infrastructure.adapter.out.persistence.adapter;

import com.davivienda.taskflow.domain.enums.ProjectRole;
import com.davivienda.taskflow.domain.model.ProjectMember;
import com.davivienda.taskflow.domain.port.out.ProjectMemberRepositoryPort;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.mapper.ProjectMemberMapper;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.repository.JpaProjectMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProjectMemberRepositoryAdapter implements ProjectMemberRepositoryPort {

    private final JpaProjectMemberRepository jpaRepository;
    private final ProjectMemberMapper mapper;

    @Override
    public ProjectMember save(ProjectMember member) {
        var entity = mapper.toEntity(member);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<ProjectMember> findByProjectIdAndUserId(UUID projectId, UUID userId) {
        return jpaRepository.findByProjectIdAndUserId(projectId, userId)
                .map(mapper::toDomain);
    }

    @Override
    public List<ProjectMember> findByProjectId(UUID projectId) {
        return jpaRepository.findByProjectId(projectId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectMember> findByUserId(UUID userId) {
        return jpaRepository.findByUserId(userId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByProjectIdAndUserId(UUID projectId, UUID userId) {
        return jpaRepository.existsByProjectIdAndUserId(projectId, userId);
    }

    @Override
    public boolean hasRole(UUID projectId, UUID userId, ProjectRole role) {
        return jpaRepository.existsByProjectIdAndUserIdAndRole(projectId, userId, role);
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }
}
