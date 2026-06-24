package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateAnalyticsReportRequestDto;
import com.semiconductor.backend.dto.request.UpdateAnalyticsReportRequestDto;
import com.semiconductor.backend.dto.response.AnalyticsReportResponseDto;
import com.semiconductor.backend.entity.AnalyticsReport;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.repository.AnalyticsReportRepository;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.serviceimpl.AnalyticsReportServiceImpl;

@ExtendWith(MockitoExtension.class)
class AnalyticsReportServiceImplTest {

    @Mock
    private AnalyticsReportRepository repository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private AnalyticsReportServiceImpl service;

    @Test
    void createAnalyticsReport_ShouldReturnResponse() {

        UUID companyId = UUID.randomUUID();

        CreateAnalyticsReportRequestDto request =
                new CreateAnalyticsReportRequestDto();

        request.setCompanyId(companyId);
        request.setReportType("SALES");
        request.setMetricValue("1000");

        Company company = new Company();
        company.setCompanyId(companyId);
        company.setCompanyName("Intel");

        AnalyticsReport report =
                new AnalyticsReport();

        report.setAnalyticsId(UUID.randomUUID());
        report.setCompany(company);
        report.setReportType("SALES");
        report.setMetricValue("1000");

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(repository.save(any(AnalyticsReport.class)))
                .thenReturn(report);

        AnalyticsReportResponseDto response =
                service.createAnalyticsReport(request);

        assertNotNull(response);
        assertEquals("SALES",
                response.getReportType());

        verify(repository)
                .save(any(AnalyticsReport.class));
    }

    @Test
    void createAnalyticsReport_WhenCompanyNotFound_ShouldThrowException() {

        UUID companyId = UUID.randomUUID();

        CreateAnalyticsReportRequestDto request =
                new CreateAnalyticsReportRequestDto();

        request.setCompanyId(companyId);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createAnalyticsReport(request));
    }

    @Test
    void getAnalyticsReportById_ShouldReturnResponse() {

        UUID analyticsId = UUID.randomUUID();

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Intel");

        AnalyticsReport report =
                new AnalyticsReport();

        report.setAnalyticsId(analyticsId);
        report.setCompany(company);

        when(repository.findById(analyticsId))
                .thenReturn(Optional.of(report));

        AnalyticsReportResponseDto response =
                service.getAnalyticsReportById(
                        analyticsId);

        assertNotNull(response);
        assertEquals(
                analyticsId,
                response.getAnalyticsId());
    }

    @Test
    void getAnalyticsReportById_WhenNotFound_ShouldThrowException() {

        UUID analyticsId = UUID.randomUUID();

        when(repository.findById(analyticsId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getAnalyticsReportById(
                        analyticsId));
    }

    @Test
    void updateAnalyticsReport_ShouldUpdateFields() {

        UUID analyticsId = UUID.randomUUID();

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());

        AnalyticsReport report =
                new AnalyticsReport();

        report.setAnalyticsId(analyticsId);
        report.setCompany(company);
        report.setReportType("OLD");

        UpdateAnalyticsReportRequestDto request =
                new UpdateAnalyticsReportRequestDto();

        request.setReportType("NEW");
        request.setMetricValue("500");

        when(repository.findById(analyticsId))
                .thenReturn(Optional.of(report));

        when(repository.save(any(AnalyticsReport.class)))
                .thenReturn(report);

        AnalyticsReportResponseDto response =
                service.updateAnalyticsReport(
                        analyticsId,
                        request);

        assertEquals(
                "NEW",
                response.getReportType());
    }

    @Test
    void deleteAnalyticsReport_ShouldCallRepository() {

        UUID analyticsId = UUID.randomUUID();
        AnalyticsReport report = new AnalyticsReport();
        report.setAnalyticsId(analyticsId);

        when(repository.findById(analyticsId))
                .thenReturn(Optional.of(report));

        service.deleteAnalyticsReport(
                analyticsId);

        verify(repository)
                .delete(report);
    }
}