package com.davivienda.taskflow.infrastructure.adapter.out.persistence.repository;

import com.davivienda.taskflow.infrastructure.adapter.out.persistence.entity.LabelEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaLabelRepository extends JpaRepository<LabelEntity, UUID> {
    List<LabelEntity> findByProjectId(UUID projectId);
}
