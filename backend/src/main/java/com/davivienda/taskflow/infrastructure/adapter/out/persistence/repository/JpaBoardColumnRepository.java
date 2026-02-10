package com.davivienda.taskflow.infrastructure.adapter.out.persistence.repository;

import com.davivienda.taskflow.infrastructure.adapter.out.persistence.entity.BoardColumnEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaBoardColumnRepository extends JpaRepository<BoardColumnEntity, UUID> {
    List<BoardColumnEntity> findByProjectIdOrderByPosition(UUID projectId);
}
