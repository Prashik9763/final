package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateAuditLogRequestDto;
import com.semiconductor.backend.dto.request.UpdateAuditLogRequestDto;
import com.semiconductor.backend.dto.response.AuditLogResponseDto;
import com.semiconductor.backend.service.AuditLogService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/audit-logs")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {

    private final AuditLogService service;

    public AuditLogController(
            AuditLogService service) {

        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AuditLogResponseDto>>
            createAuditLog(
            		@Valid
                    @RequestBody
                    CreateAuditLogRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Audit log created successfully",
                        service.createAuditLog(request)));
    }

    @GetMapping("/{auditId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AuditLogResponseDto>>
            getAuditLogById(
                    @PathVariable UUID auditId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Audit log fetched successfully",
                        service.getAuditLogById(auditId)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<AuditLogResponseDto>>>
            getAllAuditLogs() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Audit logs fetched successfully",
                        service.getAllAuditLogs()));
    }
}


