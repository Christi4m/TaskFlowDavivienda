package com.davivienda.taskflow.infrastructure.web.controller;

import com.davivienda.taskflow.application.dto.request.CreateLabelRequest;
import com.davivienda.taskflow.application.dto.response.LabelResponse;
import com.davivienda.taskflow.application.service.LabelService;
import com.davivienda.taskflow.infrastructure.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/labels")
@RequiredArgsConstructor
@Tag(name = "Labels", description = "Label management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class LabelController {

    private final LabelService labelService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create new label")
    public ResponseEntity<LabelResponse> createLabel(
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateLabelRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = labelService.createLabel(projectId, request, userDetails.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List labels in project")
    public ResponseEntity<List<LabelResponse>> getLabels(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = labelService.getLabels(projectId, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{labelId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update label (PROJECT_ADMIN only)")
    public ResponseEntity<LabelResponse> updateLabel(
            @PathVariable UUID projectId,
            @PathVariable UUID labelId,
            @Valid @RequestBody CreateLabelRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = labelService.updateLabel(projectId, labelId, request, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{labelId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete label (PROJECT_ADMIN only)")
    public ResponseEntity<Void> deleteLabel(
            @PathVariable UUID projectId,
            @PathVariable UUID labelId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        labelService.deleteLabel(projectId, labelId, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.noContent().build();
    }
}
