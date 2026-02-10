package com.davivienda.taskflow.infrastructure.adapter.out.persistence.mapper;

import com.davivienda.taskflow.domain.model.BoardColumn;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.entity.BoardColumnEntity;
import org.springframework.stereotype.Component;

@Component
public class BoardColumnMapper {

    public BoardColumn toDomain(BoardColumnEntity entity) {
        if (entity == null) return null;
        return BoardColumn.builder()
                .id(entity.getId())
                .projectId(entity.getProjectId())
                .name(entity.getName())
                .position(entity.getPosition())
                .color(entity.getColor())
                .build();
    }

    public BoardColumnEntity toEntity(BoardColumn domain) {
        if (domain == null) return null;
        return BoardColumnEntity.builder()
                .id(domain.getId())
                .projectId(domain.getProjectId())
                .name(domain.getName())
                .position(domain.getPosition())
                .color(domain.getColor())
                .build();
    }
}
