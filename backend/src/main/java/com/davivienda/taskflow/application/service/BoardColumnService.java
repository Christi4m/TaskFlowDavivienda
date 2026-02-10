package com.davivienda.taskflow.application.service;

import com.davivienda.taskflow.application.dto.request.CreateBoardColumnRequest;
import com.davivienda.taskflow.application.dto.response.BoardColumnResponse;
import com.davivienda.taskflow.domain.enums.GlobalRole;
import com.davivienda.taskflow.domain.enums.ProjectRole;
import com.davivienda.taskflow.domain.exception.ForbiddenException;
import com.davivienda.taskflow.domain.exception.ResourceNotFoundException;
import com.davivienda.taskflow.domain.model.BoardColumn;
import com.davivienda.taskflow.domain.port.out.BoardColumnRepositoryPort;
import com.davivienda.taskflow.domain.port.out.ProjectMemberRepositoryPort;
import com.davivienda.taskflow.domain.port.out.ProjectRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BoardColumnService {

    private final BoardColumnRepositoryPort columnRepository;
    private final ProjectRepositoryPort projectRepository;
    private final ProjectMemberRepositoryPort memberRepository;

    @Transactional
    public BoardColumnResponse createColumn(UUID projectId, CreateBoardColumnRequest request, 
                                           UUID currentUserId, GlobalRole userRole) {
        // Verify project exists
        projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Check permissions
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.hasRole(projectId, currentUserId, ProjectRole.PROJECT_ADMIN)) {
            throw new ForbiddenException("Only PROJECT_ADMIN can create columns");
        }

        // Get next position
        var columns = columnRepository.findByProjectIdOrderByPosition(projectId);
        int nextPosition = columns.size();

        var column = BoardColumn.builder()
                .projectId(projectId)
                .name(request.getName())
                .position(nextPosition)
                .color(request.getColor() != null ? request.getColor() : "#6B7280")
                .build();

        var saved = columnRepository.save(column);
        return mapToResponse(saved);
    }

    public List<BoardColumnResponse> getColumns(UUID projectId, UUID currentUserId, GlobalRole userRole) {
        // Verify access
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.existsByProjectIdAndUserId(projectId, currentUserId)) {
            throw new ForbiddenException("Access denied to this project");
        }

        var columns = columnRepository.findByProjectIdOrderByPosition(projectId);
        return columns.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public BoardColumnResponse updateColumn(UUID projectId, UUID columnId, CreateBoardColumnRequest request,
                                           UUID currentUserId, GlobalRole userRole) {
        var column = columnRepository.findById(columnId)
                .orElseThrow(() -> new ResourceNotFoundException("Column not found"));

        if (!column.getProjectId().equals(projectId)) {
            throw new ResourceNotFoundException("Column not found in this project");
        }

        // Check permissions
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.hasRole(projectId, currentUserId, ProjectRole.PROJECT_ADMIN)) {
            throw new ForbiddenException("Only PROJECT_ADMIN can update columns");
        }

        column.setName(request.getName());
        if (request.getColor() != null) {
            column.setColor(request.getColor());
        }

        var updated = columnRepository.save(column);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteColumn(UUID projectId, UUID columnId, UUID currentUserId, GlobalRole userRole) {
        var column = columnRepository.findById(columnId)
                .orElseThrow(() -> new ResourceNotFoundException("Column not found"));

        if (!column.getProjectId().equals(projectId)) {
            throw new ResourceNotFoundException("Column not found in this project");
        }

        // Check permissions
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.hasRole(projectId, currentUserId, ProjectRole.PROJECT_ADMIN)) {
            throw new ForbiddenException("Only PROJECT_ADMIN can delete columns");
        }

        columnRepository.delete(columnId);
    }

    private BoardColumnResponse mapToResponse(BoardColumn column) {
        return BoardColumnResponse.builder()
                .id(column.getId())
                .projectId(column.getProjectId())
                .name(column.getName())
                .position(column.getPosition())
                .color(column.getColor())
                .build();
    }
}
