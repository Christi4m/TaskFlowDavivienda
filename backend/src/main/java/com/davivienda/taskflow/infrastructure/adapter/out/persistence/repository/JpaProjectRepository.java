package com.davivienda.taskflow.infrastructure.adapter.out.persistence.repository;

import com.davivienda.taskflow.infrastructure.adapter.out.persistence.entity.ProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaProjectRepository extends JpaRepository<ProjectEntity, UUID> {
    
    @Query("SELECT DISTINCT p FROM ProjectEntity p " +
           "JOIN ProjectMemberEntity pm ON pm.projectId = p.id " +
           "WHERE pm.userId = :userId")
    List<ProjectEntity> findByUserId(@Param("userId") UUID userId);
}
