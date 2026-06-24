package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateFeasibilityAnalysisRequestDto;
import com.semiconductor.backend.dto.request.UpdateFeasibilityAnalysisRequestDto;
import com.semiconductor.backend.dto.response.FeasibilityAnalysisResponseDto;
import com.semiconductor.backend.service.FeasibilityAnalysisService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/feasibility-analyses")
@SecurityRequirement(name = "bearerAuth")
public class FeasibilityAnalysisController {

    private final FeasibilityAnalysisService service;

    public FeasibilityAnalysisController(
            FeasibilityAnalysisService service) {

        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FeasibilityAnalysisResponseDto>>
            create(@Valid @RequestBody CreateFeasibilityAnalysisRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Created successfully",
                        service.createFeasibilityAnalysis(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FeasibilityAnalysisResponseDto>>
            getById(@PathVariable UUID id) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Fetched successfully",
                        service.getFeasibilityAnalysisById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FeasibilityAnalysisResponseDto>>>
            getAll() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Fetched successfully",
                        service.getAllFeasibilityAnalyses()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FeasibilityAnalysisResponseDto>>
            update(
                    @PathVariable UUID id,
                    @Valid
                    @RequestBody UpdateFeasibilityAnalysisRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Updated successfully",
                        service.updateFeasibilityAnalysis(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>>
            delete(@PathVariable UUID id) {

        service.deleteFeasibilityAnalysis(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<FeasibilityAnalysisResponseDto>>>
            paged(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size,
                    @RequestParam(defaultValue = "feasibilityId") String sortBy,
                    @RequestParam(defaultValue = "asc") String direction,
                    @RequestParam(defaultValue = "") String keyword) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Fetched successfully",
                        service.getFeasibilityAnalyses(
                                page,
                                size,
                                sortBy,
                                direction,
                                keyword)));
    }
    @GetMapping("/requirement/{requirementId}")
    public ResponseEntity<ApiResponse<FeasibilityAnalysisResponseDto>>
            getByRequirementId(
                    @PathVariable UUID requirementId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Feasibility analysis fetched successfully",
                        service.getByRequirementId(requirementId)));
    }
}


