package com.semiconductor.backend.controller;


import java.util.List;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateProjectRequestDto;
import com.semiconductor.backend.dto.request.UpdateProjectRequestDto;
import com.semiconductor.backend.dto.response.ProjectResponseDto;
import com.semiconductor.backend.service.ProjectService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/projects")
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(
            ProjectService projectService) {

        this.projectService = projectService;
    }

    @PostMapping
    @PreAuthorize("hasRole('DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<ProjectResponseDto>>
            createProject(
                    @Valid
                    @RequestBody
                    CreateProjectRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project created successfully",
                        projectService.createProject(request)));
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ApiResponse<ProjectResponseDto>>
            getProjectById(
                    @PathVariable UUID projectId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project fetched successfully",
                        projectService.getProjectById(projectId)));
    }
    @PutMapping("/{projectId}/status")
    @PreAuthorize("hasRole('DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<ProjectResponseDto>>
            updateProjectStatus(
                    @PathVariable UUID projectId,
                    @RequestParam String status) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project status updated successfully",
                        projectService.updateProjectStatus(
                                projectId,
                                status)));
    }
    @PutMapping("/{projectId}/complete")
    @PreAuthorize("hasRole('DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<ProjectResponseDto>>
            completeProject(
                    @PathVariable UUID projectId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project completed successfully",
                        projectService.completeProject(
                                projectId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProjectResponseDto>>>
            getAllProjects() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Projects fetched successfully",
                        projectService.getAllProjects()));
    }

    @PutMapping("/{projectId}")
    @PreAuthorize("hasRole('DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<ProjectResponseDto>>
            updateProject(
                    @PathVariable UUID projectId,
                    @Valid
                    @RequestBody UpdateProjectRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project updated successfully",
                        projectService.updateProject(
                                projectId,
                                request)));
    }

    @DeleteMapping("/{projectId}")
    @PreAuthorize("hasRole('DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<String>>
            deleteProject(
                    @PathVariable UUID projectId) {

        projectService.deleteProject(projectId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<ProjectResponseDto>>>
            getProjectsPaged(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size,
                    @RequestParam(defaultValue = "projectId") String sortBy,
                    @RequestParam(defaultValue = "asc") String direction,
                    @RequestParam(defaultValue = "") String keyword) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Projects fetched successfully",
                        projectService.getProjects(
                                page,
                                size,
                                sortBy,
                                direction,
                                keyword)));
    }
}


