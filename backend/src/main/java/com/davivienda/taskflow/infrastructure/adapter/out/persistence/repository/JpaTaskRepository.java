package com.davivienda.taskflow.infrastructure.adapter.out.persistence.repository;

import com.davivienda.taskflow.infrastructure.adapter.out.persistence.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaTaskRepository extends JpaRepository<TaskEntity, UUID> {
    List<TaskEntity> findByProjectId(UUID projectId);
    List<TaskEntity> findByColumnIdOrderByPosition(UUID columnId);
}
