package com.davivienda.taskflow.infrastructure.adapter.out.persistence.mapper;

import com.davivienda.taskflow.domain.model.ProjectMember;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.entity.ProjectMemberEntity;
import org.springframework.stereotype.Component;

@Component
public class ProjectMemberMapper {

    public ProjectMember toDomain(ProjectMemberEntity entity) {
        if (entity == null) return null;
        return ProjectMember.builder()
                .id(entity.getId())
                .projectId(entity.getProjectId())
                .userId(entity.getUserId())
                .role(entity.getRole())
                .joinedAt(entity.getJoinedAt())
                .build();
    }

    public ProjectMemberEntity toEntity(ProjectMember domain) {
        if (domain == null) return null;
        return ProjectMemberEntity.builder()
                .id(domain.getId())
                .projectId(domain.getProjectId())
                .userId(domain.getUserId())
                .role(domain.getRole())
                .joinedAt(domain.getJoinedAt())
                .build();
    }
}
