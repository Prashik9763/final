package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.dto.request.CreateAnalyticsReportRequestDto;
import com.semiconductor.backend.dto.request.UpdateAnalyticsReportRequestDto;
import com.semiconductor.backend.dto.response.AnalyticsReportResponseDto;

public interface AnalyticsReportService {

    AnalyticsReportResponseDto createAnalyticsReport(
            CreateAnalyticsReportRequestDto request);

    AnalyticsReportResponseDto getAnalyticsReportById(
            UUID analyticsId);

    List<AnalyticsReportResponseDto>
            getAllAnalyticsReports();

    AnalyticsReportResponseDto updateAnalyticsReport(
            UUID analyticsId,
            UpdateAnalyticsReportRequestDto request);

    void deleteAnalyticsReport(
            UUID analyticsId);

    List<AnalyticsReportResponseDto> getReportsByCompany(UUID companyId);

    Page<AnalyticsReportResponseDto> getPagedReports(Pageable pageable);
}

