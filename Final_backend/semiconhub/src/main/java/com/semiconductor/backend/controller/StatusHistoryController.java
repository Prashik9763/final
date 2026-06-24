package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateStatusHistoryRequestDto;
import com.semiconductor.backend.dto.request.UpdateStatusHistoryRequestDto;
import com.semiconductor.backend.dto.response.StatusHistoryResponseDto;
import com.semiconductor.backend.service.StatusHistoryService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/status-history")
@SecurityRequirement(name = "bearerAuth")
public class StatusHistoryController {

    private final StatusHistoryService service;

    public StatusHistoryController(
            StatusHistoryService service) {

        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StatusHistoryResponseDto>>
            createStatusHistory(
            		@Valid
                    @RequestBody CreateStatusHistoryRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Status history created successfully",
                        service.createStatusHistory(request)));
    }

    @GetMapping("/{historyId}")
    public ResponseEntity<ApiResponse<StatusHistoryResponseDto>>
            getStatusHistoryById(
                    @PathVariable UUID historyId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Status history fetched successfully",
                        service.getStatusHistoryById(historyId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<StatusHistoryResponseDto>>>
            getAllStatusHistories() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Status histories fetched successfully",
                        service.getAllStatusHistories()));
    }

    @PutMapping("/{historyId}")
    public ResponseEntity<ApiResponse<StatusHistoryResponseDto>>
            updateStatusHistory(
                    @PathVariable UUID historyId,
                    @RequestBody UpdateStatusHistoryRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Status history updated successfully",
                        service.updateStatusHistory(
                                historyId,
                                request)));
    }

    @DeleteMapping("/{historyId}")
    public ResponseEntity<ApiResponse<String>>
            deleteStatusHistory(
                    @PathVariable UUID historyId) {

        service.deleteStatusHistory(historyId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Status history deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/entity/{type}/{id}")
    public ResponseEntity<ApiResponse<List<StatusHistoryResponseDto>>>
            getStatusHistoryByEntity(
                    @PathVariable("type") String entityType,
                    @PathVariable("id") UUID entityId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Status history fetched successfully",
                        service.getStatusHistoryByEntity(entityType, entityId)));
    }
    
    
}
