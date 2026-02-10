package com.davivienda.taskflow.domain.model;

import com.davivienda.taskflow.domain.enums.ProjectRole;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectMember {
    private UUID id;
    private UUID projectId;
    private UUID userId;
    private ProjectRole role;
    private LocalDateTime joinedAt;
}
