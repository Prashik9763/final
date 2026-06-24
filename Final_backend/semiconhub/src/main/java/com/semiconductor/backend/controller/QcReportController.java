package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateQcReportRequestDto;
import com.semiconductor.backend.dto.request.UpdateQcReportRequestDto;
import com.semiconductor.backend.dto.response.QcReportResponseDto;
import com.semiconductor.backend.service.QcReportService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/qc-reports")
@SecurityRequirement(name = "bearerAuth")
@Tag(
        name = "QC Report APIs",
        description = "Quality Control Report APIs")
public class QcReportController {

    private final QcReportService qcReportService;

    public QcReportController(
            QcReportService qcReportService) {

        this.qcReportService = qcReportService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MANUFACTURER')")
    @Operation(summary = "Create QC Report")
    public ResponseEntity<ApiResponse<QcReportResponseDto>>
            createQcReport(
                    @Valid
                    @RequestBody
                    CreateQcReportRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "QC Report created successfully",
                        qcReportService.createQcReport(
                                request)));
    }

    @GetMapping("/{qcReportId}")
    public ResponseEntity<ApiResponse<QcReportResponseDto>>
            getQcReportById(
                    @PathVariable UUID qcReportId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "QC Report fetched successfully",
                        qcReportService.getQcReportById(
                                qcReportId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<QcReportResponseDto>>>
            getAllQcReports() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "QC Reports fetched successfully",
                        qcReportService.getAllQcReports()));
    }

    @PutMapping("/{qcReportId}")
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<QcReportResponseDto>>
            updateQcReport(
                    @PathVariable UUID qcReportId,
                    @Valid
                    @RequestBody
                    UpdateQcReportRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "QC Report updated successfully",
                        qcReportService.updateQcReport(
                                qcReportId,
                                request)));
    }

    @DeleteMapping("/{qcReportId}")
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<String>>
            deleteQcReport(
                    @PathVariable UUID qcReportId) {

        qcReportService.deleteQcReport(
                qcReportId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "QC Report deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<QcReportResponseDto>>>
            getQcReportsPaged(

                    @RequestParam(defaultValue = "0")
                    int page,

                    @RequestParam(defaultValue = "10")
                    int size,

                    @RequestParam(defaultValue = "qcReportId")
                    String sortBy,

                    @RequestParam(defaultValue = "asc")
                    String direction) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "QC Reports fetched successfully",
                        qcReportService.getQcReports(
                                page,
                                size,
                                sortBy,
                                direction)));
    }

    @GetMapping("/batch/{batchId}")
    public ResponseEntity<ApiResponse<Page<QcReportResponseDto>>>
            getQcReportsByBatch(

                    @PathVariable UUID batchId,

                    @RequestParam(defaultValue = "0")
                    int page,

                    @RequestParam(defaultValue = "10")
                    int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "QC Reports fetched successfully",
                        qcReportService.getQcReportsByBatch(
                                batchId,
                                page,
                                size)));
    }
    
    @PutMapping("/{qcReportId}/pass")
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<QcReportResponseDto>>
            passQcReport(
                    @PathVariable UUID qcReportId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "QC Report passed successfully",
                        qcReportService.passQcReport(
                                qcReportId)));
    }

    @PutMapping("/{qcReportId}/fail")
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<QcReportResponseDto>>
            failQcReport(
                    @PathVariable UUID qcReportId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "QC Report failed successfully",
                        qcReportService.failQcReport(
                                qcReportId)));
    }

    @PutMapping("/{qcReportId}/retest")
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<QcReportResponseDto>>
            retestQcReport(
                    @PathVariable UUID qcReportId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "QC Report marked for retest",
                        qcReportService.retestQcReport(
                                qcReportId)));
    }
    
    
}


