package com.davivienda.taskflow.domain.port.out;

import com.davivienda.taskflow.domain.model.Project;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRepositoryPort {
    Project save(Project project);
    Optional<Project> findById(UUID id);
    List<Project> findByUserId(UUID userId);
    List<Project> findAll();
}
