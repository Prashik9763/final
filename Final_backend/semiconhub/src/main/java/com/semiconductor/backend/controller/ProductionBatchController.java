package com.semiconductor.backend.controller;


import java.util.List;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateProductionBatchRequestDto;
import com.semiconductor.backend.dto.request.UpdateProductionBatchRequestDto;
import com.semiconductor.backend.dto.response.ProductionBatchResponseDto;
import com.semiconductor.backend.service.ProductionBatchService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/batches")
@Tag(
        name = "Production Batch APIs",
        description = "Production Batch Management APIs")
public class ProductionBatchController {

    private final ProductionBatchService productionBatchService;

    public ProductionBatchController(
            ProductionBatchService productionBatchService) {

        this.productionBatchService = productionBatchService;
    }

    @Operation(summary = "Create Production Batch")
    @PostMapping
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<ProductionBatchResponseDto>>
            createBatch(
                    @Valid
                    @RequestBody
                    CreateProductionBatchRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Production batch created successfully",
                        productionBatchService.createBatch(
                                request)));
    }

    @Operation(summary = "Get Production Batch By Id")
    @GetMapping("/{batchId}")
    public ResponseEntity<ApiResponse<ProductionBatchResponseDto>>
            getBatchById(
                    @PathVariable UUID batchId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Batch fetched successfully",
                        productionBatchService.getBatchById(
                                batchId)));
    }

    @Operation(summary = "Get All Production Batches")
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductionBatchResponseDto>>>
            getAllBatches() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Production batches retrieved successfully",
                        productionBatchService.getAllBatches()));
    }

    @Operation(summary = "Update Production Batch")
    @PutMapping("/{batchId}")
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<ProductionBatchResponseDto>>
            updateBatch(
                    @PathVariable UUID batchId,
                    @Valid
                    @RequestBody
                    UpdateProductionBatchRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Batch updated successfully",
                        productionBatchService.updateBatch(
                                batchId,
                                request)));
    }

    @Operation(summary = "Delete Production Batch")
    @DeleteMapping("/{batchId}")
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<String>>
            deleteBatch(
                    @PathVariable UUID batchId) {

        productionBatchService.deleteBatch(
                batchId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Batch deleted successfully",
                        "Batch deleted successfully"));
    }

    @Operation(summary = "Get Production Batches With Pagination")
    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<ProductionBatchResponseDto>>>
            getBatchesPaged(

                    @RequestParam(defaultValue = "0")
                    int page,

                    @RequestParam(defaultValue = "10")
                    int size,

                    @RequestParam(defaultValue = "batchCode")
                    String sortBy,

                    @RequestParam(defaultValue = "asc")
                    String direction) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Production batches retrieved successfully",
                        productionBatchService.getBatches(
                                page,
                                size,
                                sortBy,
                                direction)));
    }

    @Operation(summary = "Get Production Batches By Chip")
    @GetMapping("/chip/{chipId}")
    public ResponseEntity<ApiResponse<Page<ProductionBatchResponseDto>>>
            getBatchesByChip(

                    @PathVariable UUID chipId,

                    @RequestParam(defaultValue = "0")
                    int page,

                    @RequestParam(defaultValue = "10")
                    int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Production Batch retrieved successfully",
                        productionBatchService.getBatchesByChip(
                                chipId,
                                page,
                                size)));
    }
    
    @PutMapping("/{batchId}/start")
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<ProductionBatchResponseDto>>
            startBatch(
                    @PathVariable UUID batchId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Batch started successfully",
                        productionBatchService.startBatch(
                                batchId)));
    }

    @PutMapping("/{batchId}/complete")
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<ProductionBatchResponseDto>>
            completeBatch(
                    @PathVariable UUID batchId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Batch completed successfully",
                        productionBatchService.completeBatch(
                                batchId)));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<ApiResponse<Page<ProductionBatchResponseDto>>>
            getBatchesByCompany(

                    @PathVariable UUID companyId,

                    @RequestParam(defaultValue = "0")
                    int page,

                    @RequestParam(defaultValue = "10")
                    int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Production batches retrieved successfully",
                        productionBatchService.getBatchesByCompany(
                                companyId,
                                page,
                                size)));
    }
}

