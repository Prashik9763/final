package com.semiconductor.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateProjectMilestoneRequestDto;
import com.semiconductor.backend.dto.request.UpdateProjectMilestoneRequestDto;
import com.semiconductor.backend.dto.response.ProjectMilestoneResponseDto;
import com.semiconductor.backend.service.ProjectMilestoneService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/project-milestones")
@SecurityRequirement(name = "bearerAuth")
public class ProjectMilestoneController {

    private final ProjectMilestoneService service;

    public ProjectMilestoneController(
            ProjectMilestoneService service) {

        this.service = service;
    }
    @PutMapping("/{milestoneId}/start")
    @PreAuthorize("hasRole('DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<ProjectMilestoneResponseDto>>
            startProjectMilestone(
                    @PathVariable UUID milestoneId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project milestone started successfully",
                        service.startProjectMilestone(
                                milestoneId)));
    }
    @PutMapping("/{milestoneId}/complete")
    @PreAuthorize("hasRole('DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<ProjectMilestoneResponseDto>>
            completeProjectMilestone(
                    @PathVariable UUID milestoneId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project milestone completed successfully",
                        service.completeProjectMilestone(
                                milestoneId)));
    }

    @PostMapping
    @PreAuthorize("hasRole('DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<ProjectMilestoneResponseDto>>
            createProjectMilestone(
                    @Valid
                    @RequestBody
                    CreateProjectMilestoneRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project milestone created successfully",
                        service.createProjectMilestone(
                                request)));
    }

    @GetMapping("/{milestoneId}")
    public ResponseEntity<ApiResponse<ProjectMilestoneResponseDto>>
            getProjectMilestoneById(
                    @PathVariable
                    UUID milestoneId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project milestone fetched successfully",
                        service.getProjectMilestoneById(
                                milestoneId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProjectMilestoneResponseDto>>>
            getAllProjectMilestones() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project milestones fetched successfully",
                        service.getAllProjectMilestones()));
    }

    @PutMapping("/{milestoneId}")
    @PreAuthorize("hasRole('DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<ProjectMilestoneResponseDto>>
            updateProjectMilestone(
                    @PathVariable
                    UUID milestoneId,

                    @Valid
                    @RequestBody
                    UpdateProjectMilestoneRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project milestone updated successfully",
                        service.updateProjectMilestone(
                                milestoneId,
                                request)));
    }

    @DeleteMapping("/{milestoneId}")
    @PreAuthorize("hasRole('DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<String>>
            deleteProjectMilestone(
                    @PathVariable
                    UUID milestoneId) {

        service.deleteProjectMilestone(
                milestoneId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project milestone deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<ProjectMilestoneResponseDto>>>
            getProjectMilestonesPaged(

                    @RequestParam(defaultValue = "0")
                    int page,

                    @RequestParam(defaultValue = "10")
                    int size,

                    @RequestParam(defaultValue = "milestoneId")
                    String sortBy,

                    @RequestParam(defaultValue = "asc")
                    String direction) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project milestones fetched successfully",
                        service.getProjectMilestones(
                                page,
                                size,
                                sortBy,
                                direction)));
    }
}



