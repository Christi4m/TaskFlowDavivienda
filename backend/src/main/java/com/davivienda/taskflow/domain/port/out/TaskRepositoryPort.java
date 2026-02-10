package com.davivienda.taskflow.domain.port.out;

import com.davivienda.taskflow.domain.model.Task;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepositoryPort {
    Task save(Task task);
    Optional<Task> findById(UUID id);
    List<Task> findByProjectId(UUID projectId);
    List<Task> findByColumnIdOrderByPosition(UUID columnId);
    List<Task> saveAll(List<Task> tasks);
    void delete(UUID id);
}
