package com.semiconductor.backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateQcReportRequestDto;
import com.semiconductor.backend.dto.request.UpdateQcReportRequestDto;
import com.semiconductor.backend.dto.response.QcReportResponseDto;

public interface QcReportService {

    QcReportResponseDto createQcReport(
            CreateQcReportRequestDto request);

    QcReportResponseDto getQcReportById(
            UUID qcReportId);

    List<QcReportResponseDto> getAllQcReports();

    QcReportResponseDto updateQcReport(
            UUID qcReportId,
            UpdateQcReportRequestDto request);

    void deleteQcReport(
            UUID qcReportId);

    Page<QcReportResponseDto> getQcReports(
            int page,
            int size,
            String sortBy,
            String direction);

    Page<QcReportResponseDto> getQcReportsByBatch(
            UUID batchId,
            int page,
            int size);
    
    QcReportResponseDto passQcReport(
            UUID qcReportId);

    QcReportResponseDto failQcReport(
            UUID qcReportId);

    QcReportResponseDto retestQcReport(
            UUID qcReportId);
    
    

   
}
