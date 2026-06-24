package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateChipRequestDto;
import com.semiconductor.backend.dto.request.UpdateChipRequestDto;
import com.semiconductor.backend.dto.response.ChipResponseDto;
import com.semiconductor.backend.enums.ChipType;
import com.semiconductor.backend.service.ChipService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/chips")
@SecurityRequirement(name = "bearerAuth")
@Tag(
        name = "Chip APIs",
        description = "Manufacturer Chip Management APIs")
public class ChipController {

    private final ChipService chipService;

    public ChipController(
            ChipService chipService) {

        this.chipService = chipService;
    }

    @Operation(summary = "Create Chip")
    @PostMapping
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<ChipResponseDto>>
            createChip(
                    @Valid
                    @RequestBody
                    CreateChipRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Chip created successfully",
                        chipService.createChip(
                                request)));
    }

    @Operation(summary = "Get Chip By Id")
    @GetMapping("/{chipId}")
    public ResponseEntity<ApiResponse<ChipResponseDto>>
            getChipById(
                    @PathVariable UUID chipId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Chip retrieved successfully",
                        chipService.getChipById(
                                chipId)));
    }

    @Operation(summary = "Get All Chips")
    @GetMapping
    public ResponseEntity<ApiResponse<List<ChipResponseDto>>>
            getAllChips() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Chips retrieved successfully",
                        chipService.getAllChips()));
    }

    @Operation(summary = "Update Chip")
    @PutMapping("/{chipId}")
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<ChipResponseDto>>
            updateChip(
                    @PathVariable UUID chipId,
                    @Valid
                    @RequestBody
                    UpdateChipRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Chip updated successfully",
                        chipService.updateChip(
                                chipId,
                                request)));
    }

    @Operation(summary = "Delete Chip")
    @DeleteMapping("/{chipId}")
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<String>>
            deleteChip(
                    @PathVariable UUID chipId) {

        chipService.deleteChip(
                chipId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Chip deleted successfully",
                        "SUCCESS"));
    }

    @Operation(summary = "Get Chips With Pagination & Sorting")
    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<ChipResponseDto>>>
            getChipsPaged(

                    @RequestParam(defaultValue = "0")
                    int page,

                    @RequestParam(defaultValue = "10")
                    int size,

                    @RequestParam(defaultValue = "chipName")
                    String sortBy,

                    @RequestParam(defaultValue = "asc")
                    String direction) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Chips fetched successfully",
                        chipService.getChips(
                                page,
                                size,
                                sortBy,
                                direction)));
    }

    @Operation(summary = "Search Chips")
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<ChipResponseDto>>>
            searchChips(

                    @RequestParam String keyword,

                    @RequestParam(defaultValue = "0")
                    int page,

                    @RequestParam(defaultValue = "10")
                    int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Search successful",
                        chipService.searchChips(
                                keyword,
                                page,
                                size)));
    }

    @Operation(summary = "Get Chips By Company")
    @GetMapping("/company/{companyId}")
    public ResponseEntity<ApiResponse<Page<ChipResponseDto>>>
            getChipsByCompany(

                    @PathVariable UUID companyId,

                    @RequestParam(defaultValue = "0")
                    int page,

                    @RequestParam(defaultValue = "10")
                    int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Chips retrieved successfully",
                        chipService.getChipsByCompany(
                                companyId,
                                page,
                                size)));
    }
    
    @GetMapping("/type/{chipType}")
    public ResponseEntity<ApiResponse<Page<ChipResponseDto>>>
            getChipsByType(
                    @PathVariable ChipType chipType,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Chips fetched successfully",
                        chipService.getChipsByType(
                                chipType,
                                page,
                                size)));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<ChipResponseDto>>>
            getActiveChips() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Active chips retrieved successfully",
                        chipService.getActiveChips()));
    }

    @Operation(summary = "Get Chips for Marketplace")
    @GetMapping("/marketplace")
    public ResponseEntity<ApiResponse<Page<ChipResponseDto>>>
            getMarketplaceChips(
                    @RequestParam(required = false) String keyword,
                    @RequestParam(required = false) ChipType chipType,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Marketplace chips fetched successfully",
                        chipService.getMarketplaceChips(keyword, chipType, page, size)));
    }
}
