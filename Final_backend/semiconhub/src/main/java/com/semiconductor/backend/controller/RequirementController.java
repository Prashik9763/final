package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateRequirementRequestDto;
import com.semiconductor.backend.dto.request.UpdateRequirementRequestDto;
import com.semiconductor.backend.dto.response.RequirementResponseDto;
import com.semiconductor.backend.service.RequirementService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/requirements")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Requirement APIs")
public class RequirementController {

    private final RequirementService requirementService;

    public RequirementController(
            RequirementService requirementService) {

        this.requirementService = requirementService;
    }

    @PostMapping
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<RequirementResponseDto>>
            createRequirement(
                    @Valid
                    @RequestBody
                    CreateRequirementRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Requirement created successfully",
                        requirementService.createRequirement(request)));
    }

    @GetMapping("/{requirementId}")
    public ResponseEntity<ApiResponse<RequirementResponseDto>>
            getRequirementById(
                    @PathVariable UUID requirementId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Requirement fetched successfully",
                        requirementService.getRequirementById(
                                requirementId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RequirementResponseDto>>>
            getAllRequirements() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Requirements fetched successfully",
                        requirementService.getAllRequirements()));
    }

    @PutMapping("/{requirementId}")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<RequirementResponseDto>>
            updateRequirement(
                    @PathVariable UUID requirementId,
                    @Valid
                    @RequestBody UpdateRequirementRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Requirement updated successfully",
                        requirementService.updateRequirement(
                                requirementId,
                                request)));
    }

    @DeleteMapping("/{requirementId}")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<String>>
            deleteRequirement(
                    @PathVariable UUID requirementId) {

        requirementService.deleteRequirement(
                requirementId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Requirement deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<RequirementResponseDto>>>
            getRequirementsPaged(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size,
                    @RequestParam(defaultValue = "title") String sortBy,
                    @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Requirements fetched successfully",
                        requirementService.getRequirements(
                                page,
                                size,
                                sortBy,
                                direction)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<RequirementResponseDto>>>
            searchRequirements(
                    @RequestParam String keyword,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Search successful",
                        requirementService.searchRequirements(
                                keyword,
                                page,
                                size)));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<ApiResponse<Page<RequirementResponseDto>>>
            getRequirementsByCompany(
                    @PathVariable UUID companyId,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Requirements fetched successfully",
                        requirementService.getRequirementsByCompany(
                                companyId,
                                page,
                                size)));
    }

@PostMapping("/draft")
@PreAuthorize("hasRole('BUYER')")
public ResponseEntity<ApiResponse<RequirementResponseDto>>
saveDraftRequirement(
        @Valid
        @RequestBody
        CreateRequirementRequestDto request) {

    return ResponseEntity.ok(
            new ApiResponse<>(
                    true,
                    "Requirement draft saved successfully",
                    requirementService
                            .saveDraftRequirement(
                                    request)));
}



@PutMapping("/{requirementId}/submit")
@PreAuthorize("hasRole('BUYER')")
public ResponseEntity<ApiResponse<RequirementResponseDto>>
submitRequirement(
        @PathVariable UUID requirementId) {

    return ResponseEntity.ok(
            new ApiResponse<>(
                    true,
                    "Requirement submitted successfully",
                    requirementService
                            .submitRequirement(
                                    requirementId)));
}
}
