package com.davivienda.taskflow.application.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MoveTaskRequest {
    @NotNull(message = "Target column ID is required")
    private UUID targetColumnId;

    @NotNull(message = "New position is required")
    private Integer newPosition;
}
