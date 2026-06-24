package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateProjectEngineerRequestDto;
import com.semiconductor.backend.dto.request.UpdateProjectEngineerRequestDto;
import com.semiconductor.backend.dto.response.ProjectEngineerResponseDto;
import com.semiconductor.backend.service.ProjectEngineerService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/project-engineers")
@SecurityRequirement(name = "bearerAuth")
public class ProjectEngineerController {

    private final ProjectEngineerService service;

    public ProjectEngineerController(
            ProjectEngineerService service) {
        this.service = service;
    }
    @GetMapping("/project/{projectId}")
    public ResponseEntity<ApiResponse<List<ProjectEngineerResponseDto>>>
            getByProjectId(
                    @PathVariable UUID projectId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project engineers fetched successfully",
                        service.getProjectEngineersByProjectId(
                                projectId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectEngineerResponseDto>>
            create(@Valid @RequestBody CreateProjectEngineerRequestDto request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        new ApiResponse<>(
                                true,
                                "Created successfully",
                                service.createProjectEngineer(request)));
    }
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProjectEngineerResponseDto>>
            getById(@PathVariable UUID id) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Fetched successfully",
                        service.getProjectEngineerById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProjectEngineerResponseDto>>>
            getAll() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Fetched successfully",
                        service.getAllProjectEngineers()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProjectEngineerResponseDto>>
            update(
                    @PathVariable UUID id,
                    @Valid
                    @RequestBody UpdateProjectEngineerRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Updated successfully",
                        service.updateProjectEngineer(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>>
            delete(@PathVariable UUID id) {

        service.deleteProjectEngineer(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<ProjectEngineerResponseDto>>>
            paged(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size,
                    @RequestParam(defaultValue = "projectEngineerId") String sortBy,
                    @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Fetched successfully",
                        service.getProjectEngineers(
                                page,
                                size,
                                sortBy,
                                direction)));
    }
}
