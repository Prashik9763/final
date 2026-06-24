package com.semiconductor.backend.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.StatusHistory;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.StatusHistoryRepository;

import org.springframework.beans.factory.annotation.Autowired;

@Transactional
class StatusHistoryControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private StatusHistoryRepository statusHistoryRepository;

    private UUID historyId;
    private UUID userId;

    @BeforeEach
    void setup() {

        Company company =
                testDataFactory.createCompany();

        Role role =
                testDataFactory.createRole();

        Department department =
                testDataFactory.createDepartment(
                        company);

        User user =
                testDataFactory.createUser(
                        company,
                        role,
                        department);

        userId =
                user.getUserId();

        StatusHistory history =
                new StatusHistory();

        history.setEntityType(
                "RFQ");

        history.setEntityId(
                UUID.randomUUID());

        history.setOldStatus(
                "PENDING");

        history.setNewStatus(
                "APPROVED");

        history.setUpdatedBy(
                user);

        history =
                statusHistoryRepository.save(
                        history);

        historyId =
                history.getHistoryId();
    }

    @Test
    void createStatusHistoryShouldExecute()
            throws Exception {

        String requestBody = """
        {
            "entityType":"RFQ",
            "entityId":"%s",
            "oldStatus":"PENDING",
            "newStatus":"APPROVED",
            "updatedBy":"%s"
        }
        """
        .formatted(
                UUID.randomUUID(),
                userId);

        mockMvc.perform(
                post("/api/v1/status-history")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getAllStatusHistoriesShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/status-history"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getStatusHistoryByIdShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/status-history/"
                        + historyId))
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateStatusHistoryShouldExecute()
            throws Exception {

        String requestBody = """
        {
            "oldStatus":"REVIEW",
            "newStatus":"COMPLETED"
        }
        """;

        mockMvc.perform(
                put("/api/v1/status-history/"
                        + historyId)
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void deleteStatusHistoryShouldExecute()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/status-history/"
                        + historyId))
                .andExpect(
                        status().isOk());
    }
    @Test
    void getStatusHistoryByInvalidIdShouldFail()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/status-history/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }
    @Test
    void updateStatusHistoryByInvalidIdShouldFail()
            throws Exception {

        String requestBody = """
        {
            "oldStatus":"OLD",
            "newStatus":"NEW"
        }
        """;

        mockMvc.perform(
                put("/api/v1/status-history/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }
}