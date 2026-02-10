package com.davivienda.taskflow.infrastructure.adapter.out.persistence.adapter;

import com.davivienda.taskflow.domain.model.Task;
import com.davivienda.taskflow.domain.port.out.TaskRepositoryPort;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.mapper.TaskMapper;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.repository.JpaTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TaskRepositoryAdapter implements TaskRepositoryPort {

    private final JpaTaskRepository jpaRepository;
    private final TaskMapper mapper;

    @Override
    public Task save(Task task) {
        var entity = mapper.toEntity(task);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Task> findByProjectId(UUID projectId) {
        return jpaRepository.findByProjectId(projectId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> findByColumnIdOrderByPosition(UUID columnId) {
        return jpaRepository.findByColumnIdOrderByPosition(columnId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> saveAll(List<Task> tasks) {
        var entities = tasks.stream()
                .map(mapper::toEntity)
                .collect(Collectors.toList());
        var saved = jpaRepository.saveAll(entities);
        return saved.stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }
}
