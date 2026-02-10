package com.davivienda.taskflow.application.dto.response;

import com.davivienda.taskflow.domain.enums.TaskPriority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {
    private UUID id;
    private String title;
    private String description;
    private TaskPriority priority;
    private UUID columnId;
    private Integer position;
    private LocalDateTime dueDate;
    private UUID assigneeId;
    private UUID reporterId;
    private UUID projectId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
