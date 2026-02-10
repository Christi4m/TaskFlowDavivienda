package com.davivienda.taskflow.application.dto.response;

import com.davivienda.taskflow.domain.enums.ProjectRole;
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
public class ProjectMemberResponse {
    private UUID id;
    private UUID projectId;
    private UUID userId;
    private String userFullName;
    private String userEmail;
    private ProjectRole role;
    private LocalDateTime joinedAt;
}
