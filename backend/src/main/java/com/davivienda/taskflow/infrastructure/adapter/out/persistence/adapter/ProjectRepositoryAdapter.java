package com.davivienda.taskflow.infrastructure.adapter.out.persistence.adapter;

import com.davivienda.taskflow.domain.model.Project;
import com.davivienda.taskflow.domain.port.out.ProjectRepositoryPort;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.mapper.ProjectMapper;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.repository.JpaProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProjectRepositoryAdapter implements ProjectRepositoryPort {

    private final JpaProjectRepository jpaRepository;
    private final ProjectMapper mapper;

    @Override
    public Project save(Project project) {
        var entity = mapper.toEntity(project);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Project> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Project> findByUserId(UUID userId) {
        return jpaRepository.findByUserId(userId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Project> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
}
