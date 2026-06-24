package com.semiconductor.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateAnalyticsReportRequestDto;
import com.semiconductor.backend.dto.request.UpdateAnalyticsReportRequestDto;
import com.semiconductor.backend.dto.response.AnalyticsReportResponseDto;
import com.semiconductor.backend.service.AnalyticsReportService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/analytics-reports")
@SecurityRequirement(name = "bearerAuth")
public class AnalyticsReportController {

    private final AnalyticsReportService service;

    public AnalyticsReportController(
            AnalyticsReportService service) {

        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AnalyticsReportResponseDto>>
            createAnalyticsReport(
                    @Valid
                    @RequestBody
                    CreateAnalyticsReportRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Analytics report created successfully",
                        service.createAnalyticsReport(request)));
    }

    @GetMapping("/{analyticsId}")
    public ResponseEntity<ApiResponse<AnalyticsReportResponseDto>>
            getAnalyticsReportById(
                    @PathVariable UUID analyticsId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Analytics report fetched successfully",
                        service.getAnalyticsReportById(
                                analyticsId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AnalyticsReportResponseDto>>>
            getAllAnalyticsReports() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Analytics reports fetched successfully",
                        service.getAllAnalyticsReports()));
    }

    @PutMapping("/{analyticsId}")
    public ResponseEntity<ApiResponse<AnalyticsReportResponseDto>>
            updateAnalyticsReport(
                    @PathVariable UUID analyticsId,
                    @Valid
                    @RequestBody
                    UpdateAnalyticsReportRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Analytics report updated successfully",
                        service.updateAnalyticsReport(
                                analyticsId,
                                request)));
    }

    @DeleteMapping("/{analyticsId}")
    public ResponseEntity<ApiResponse<String>>
            deleteAnalyticsReport(
                    @PathVariable UUID analyticsId) {

        service.deleteAnalyticsReport(
                analyticsId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Analytics report deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<ApiResponse<List<AnalyticsReportResponseDto>>>
            getReportsByCompany(@PathVariable UUID companyId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Analytics reports fetched successfully",
                        service.getReportsByCompany(companyId)));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<AnalyticsReportResponseDto>>>
            getPagedReports(Pageable pageable) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Paged analytics reports fetched successfully",
                        service.getPagedReports(pageable)));
    }
}