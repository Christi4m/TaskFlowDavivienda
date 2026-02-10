package com.davivienda.taskflow.domain.model;

import com.davivienda.taskflow.domain.enums.TaskPriority;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task {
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
