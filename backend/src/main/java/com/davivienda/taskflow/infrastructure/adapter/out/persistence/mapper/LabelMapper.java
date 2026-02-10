package com.davivienda.taskflow.infrastructure.adapter.out.persistence.mapper;

import com.davivienda.taskflow.domain.model.Label;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.entity.LabelEntity;
import org.springframework.stereotype.Component;

@Component
public class LabelMapper {

    public Label toDomain(LabelEntity entity) {
        if (entity == null) return null;
        return Label.builder()
                .id(entity.getId())
                .projectId(entity.getProjectId())
                .name(entity.getName())
                .color(entity.getColor())
                .build();
    }

    public LabelEntity toEntity(Label domain) {
        if (domain == null) return null;
        return LabelEntity.builder()
                .id(domain.getId())
                .projectId(domain.getProjectId())
                .name(domain.getName())
                .color(domain.getColor())
                .build();
    }
}
