package com.semiconductor.backend.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.ProductionBatch;
import com.semiconductor.backend.entity.QcReport;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.QcStatus;
import com.semiconductor.backend.repository.QcReportRepository;

import org.springframework.security.test.context.support.WithMockUser;

@Transactional
@WithMockUser(roles = "MANUFACTURER")
class QcReportControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private QcReportRepository qcReportRepository;

    private UUID qcReportId;

    private ProductionBatch batch;

    private User inspector;

    @BeforeEach
    void setup() {

        Company company =
                testDataFactory.createCompany();

        Role role =
                testDataFactory.createRole();

        Department department =
                testDataFactory.createDepartment(
                        company);

        inspector =
                testDataFactory.createUser(
                        company,
                        role,
                        department);

        Chip chip =
                testDataFactory.createChip(
                        company);

        batch =
                testDataFactory.createProductionBatch(
                        chip,
                        company,
                        inspector);

        QcReport report =
                new QcReport();

        report.setBatch(
                batch);

        report.setInspector(
                inspector);

        report.setQcStatus(
                QcStatus.PENDING);

        report.setDefectNotes(
                "Initial QC Check");

        report =
                qcReportRepository.save(
                        report);

        qcReportId =
                report.getQcReportId();
    }

    @Test
    void createQcReportShouldExecute()
            throws Exception {

        String requestBody = """
        {
          "batchId":"%s",
          "inspectorId":"%s",
          "qcStatus":"PENDING",
          "defectNotes":"No defects"
        }
        """
        .formatted(
                batch.getBatchId(),
                inspector.getUserId());

        mockMvc.perform(
                post("/api/v1/qc-reports")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getQcReportByIdShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/qc-reports/"
                        + qcReportId))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getAllQcReportsShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/qc-reports"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateQcReportShouldExecute()
            throws Exception {

        String requestBody = """
        {
          "qcStatus":"PASSED",
          "defectNotes":"QC Passed"
        }
        """;

        mockMvc.perform(
                put("/api/v1/qc-reports/"
                        + qcReportId)
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void deleteQcReportShouldExecute()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/qc-reports/"
                        + qcReportId))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getQcReportsPagedShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/qc-reports/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getQcReportsByBatchShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/qc-reports/batch/"
                        + batch.getBatchId())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void passQcReportShouldExecute()
            throws Exception {

        mockMvc.perform(
                put("/api/v1/qc-reports/"
                        + qcReportId
                        + "/pass"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void failQcReportShouldExecute()
            throws Exception {

        mockMvc.perform(
                put("/api/v1/qc-reports/"
                        + qcReportId
                        + "/fail"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void retestQcReportShouldExecute()
            throws Exception {

        mockMvc.perform(
                put("/api/v1/qc-reports/"
                        + qcReportId
                        + "/retest"))
                .andExpect(
                        status().isOk());
    }
}