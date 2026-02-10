package com.davivienda.taskflow.application.service;

import com.davivienda.taskflow.application.dto.request.CreateLabelRequest;
import com.davivienda.taskflow.application.dto.response.LabelResponse;
import com.davivienda.taskflow.domain.enums.GlobalRole;
import com.davivienda.taskflow.domain.enums.ProjectRole;
import com.davivienda.taskflow.domain.exception.ForbiddenException;
import com.davivienda.taskflow.domain.exception.ResourceNotFoundException;
import com.davivienda.taskflow.domain.model.Label;
import com.davivienda.taskflow.domain.port.out.LabelRepositoryPort;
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
public class LabelService {

    private final LabelRepositoryPort labelRepository;
    private final ProjectRepositoryPort projectRepository;
    private final ProjectMemberRepositoryPort memberRepository;

    @Transactional
    public LabelResponse createLabel(UUID projectId, CreateLabelRequest request, UUID currentUserId) {
        // Verify project exists
        projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Verify user is member
        if (!memberRepository.existsByProjectIdAndUserId(projectId, currentUserId)) {
            throw new ForbiddenException("Only project members can create labels");
        }

        var label = Label.builder()
                .projectId(projectId)
                .name(request.getName())
                .color(request.getColor() != null ? request.getColor() : "#6B7280")
                .build();

        var saved = labelRepository.save(label);
        return mapToResponse(saved);
    }

    public List<LabelResponse> getLabels(UUID projectId, UUID currentUserId, GlobalRole userRole) {
        // Verify access
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.existsByProjectIdAndUserId(projectId, currentUserId)) {
            throw new ForbiddenException("Access denied to this project");
        }

        var labels = labelRepository.findByProjectId(projectId);
        return labels.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public LabelResponse updateLabel(UUID projectId, UUID labelId, CreateLabelRequest request,
                                    UUID currentUserId, GlobalRole userRole) {
        var label = labelRepository.findById(labelId)
                .orElseThrow(() -> new ResourceNotFoundException("Label not found"));

        if (!label.getProjectId().equals(projectId)) {
            throw new ResourceNotFoundException("Label not found in this project");
        }

        // Check permissions
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.hasRole(projectId, currentUserId, ProjectRole.PROJECT_ADMIN)) {
            throw new ForbiddenException("Only PROJECT_ADMIN can update labels");
        }

        label.setName(request.getName());
        if (request.getColor() != null) {
            label.setColor(request.getColor());
        }

        var updated = labelRepository.save(label);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteLabel(UUID projectId, UUID labelId, UUID currentUserId, GlobalRole userRole) {
        var label = labelRepository.findById(labelId)
                .orElseThrow(() -> new ResourceNotFoundException("Label not found"));

        if (!label.getProjectId().equals(projectId)) {
            throw new ResourceNotFoundException("Label not found in this project");
        }

        // Check permissions
        if (userRole != GlobalRole.ADMIN && 
            !memberRepository.hasRole(projectId, currentUserId, ProjectRole.PROJECT_ADMIN)) {
            throw new ForbiddenException("Only PROJECT_ADMIN can delete labels");
        }

        labelRepository.delete(labelId);
    }

    private LabelResponse mapToResponse(Label label) {
        return LabelResponse.builder()
                .id(label.getId())
                .projectId(label.getProjectId())
                .name(label.getName())
                .color(label.getColor())
                .build();
    }
}
