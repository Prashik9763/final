package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.AnalyticsReport;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.repository.AnalyticsReportRepository;

class AnalyticsReportControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private AnalyticsReportRepository analyticsReportRepository;

    @Test
    void createAnalyticsReportShouldPersistReport()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        String requestBody = """
        {
          "companyId":"%s",
          "reportType":"REVENUE",
          "metricValue":"150000"
        }
        """.formatted(
                company.getCompanyId());

        mockMvc.perform(
                post("/api/v1/analytics-reports")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        assertTrue(
                analyticsReportRepository.count() > 0);
    }

    @Test
    void createAnalyticsReportShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "companyId":"%s",
          "reportType":"REVENUE",
          "metricValue":"150000"
        }
        """.formatted(
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/analytics-reports")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllAnalyticsReportsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/analytics-reports"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getAnalyticsReportByIdShouldReturnReport()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        AnalyticsReport report =
                new AnalyticsReport();

        report.setCompany(
                company);

        report.setReportType(
                "REVENUE");

        report.setMetricValue(
                "100000");

        report =
                analyticsReportRepository.save(
                        report);

        mockMvc.perform(
                get("/api/v1/analytics-reports/"
                        + report.getAnalyticsId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getAnalyticsReportByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/analytics-reports/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateAnalyticsReportShouldUpdateData()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        AnalyticsReport report =
                new AnalyticsReport();

        report.setCompany(
                company);

        report.setReportType(
                "REVENUE");

        report.setMetricValue(
                "100000");

        report =
                analyticsReportRepository.save(
                        report);

        String requestBody = """
        {
          "reportType":"PROFIT",
          "metricValue":"250000"
        }
        """;

        mockMvc.perform(
                put("/api/v1/analytics-reports/"
                        + report.getAnalyticsId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        AnalyticsReport updated =
                analyticsReportRepository.findById(
                        report.getAnalyticsId())
                        .orElseThrow();

        assertEquals(
                "PROFIT",
                updated.getReportType());

        assertEquals(
                "250000",
                updated.getMetricValue());
    }

    @Test
    void updateAnalyticsReportShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "reportType":"PROFIT",
          "metricValue":"250000"
        }
        """;

        mockMvc.perform(
                put("/api/v1/analytics-reports/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void deleteAnalyticsReportShouldDeleteRecord()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        AnalyticsReport report =
                new AnalyticsReport();

        report.setCompany(
                company);

        report.setReportType(
                "REVENUE");

        report.setMetricValue(
                "100000");

        report =
                analyticsReportRepository.save(
                        report);

        mockMvc.perform(
                delete("/api/v1/analytics-reports/"
                        + report.getAnalyticsId()))
                .andExpect(
                        status().isOk());

        assertFalse(
                analyticsReportRepository.findById(
                        report.getAnalyticsId())
                        .isPresent());
    }

    @Test
    void deleteAnalyticsReportShouldNotFailForUnknownId()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/analytics-reports/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }
}