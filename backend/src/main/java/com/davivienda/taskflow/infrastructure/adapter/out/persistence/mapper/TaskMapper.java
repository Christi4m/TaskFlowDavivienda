package com.davivienda.taskflow.infrastructure.adapter.out.persistence.mapper;

import com.davivienda.taskflow.domain.model.Task;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.entity.TaskEntity;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public Task toDomain(TaskEntity entity) {
        if (entity == null) return null;
        return Task.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .priority(entity.getPriority())
                .columnId(entity.getColumnId())
                .position(entity.getPosition())
                .dueDate(entity.getDueDate())
                .assigneeId(entity.getAssigneeId())
                .reporterId(entity.getReporterId())
                .projectId(entity.getProjectId())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public TaskEntity toEntity(Task domain) {
        if (domain == null) return null;
        return TaskEntity.builder()
                .id(domain.getId())
                .title(domain.getTitle())
                .description(domain.getDescription())
                .priority(domain.getPriority())
                .columnId(domain.getColumnId())
                .position(domain.getPosition())
                .dueDate(domain.getDueDate())
                .assigneeId(domain.getAssigneeId())
                .reporterId(domain.getReporterId())
                .projectId(domain.getProjectId())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}
