package com.davivienda.taskflow.infrastructure.web.controller;

import com.davivienda.taskflow.application.dto.request.CreateBoardColumnRequest;
import com.davivienda.taskflow.application.dto.response.BoardColumnResponse;
import com.davivienda.taskflow.application.service.BoardColumnService;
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
@RequestMapping("/api/v1/projects/{projectId}/columns")
@RequiredArgsConstructor
@Tag(name = "Board Columns", description = "Kanban board column management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class BoardColumnController {

    private final BoardColumnService columnService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create new column (PROJECT_ADMIN only)")
    public ResponseEntity<BoardColumnResponse> createColumn(
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateBoardColumnRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = columnService.createColumn(projectId, request, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List columns in project")
    public ResponseEntity<List<BoardColumnResponse>> getColumns(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = columnService.getColumns(projectId, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{columnId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update column (PROJECT_ADMIN only)")
    public ResponseEntity<BoardColumnResponse> updateColumn(
            @PathVariable UUID projectId,
            @PathVariable UUID columnId,
            @Valid @RequestBody CreateBoardColumnRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        var response = columnService.updateColumn(projectId, columnId, request, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{columnId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete column (PROJECT_ADMIN only)")
    public ResponseEntity<Void> deleteColumn(
            @PathVariable UUID projectId,
            @PathVariable UUID columnId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        columnService.deleteColumn(projectId, columnId, userDetails.getUserId(), userDetails.getRole());
        return ResponseEntity.noContent().build();
    }
}
