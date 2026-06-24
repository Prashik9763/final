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
import com.semiconductor.backend.entity.AuditLog;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.AuditLogRepository;

class AuditLogControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private AuditLogRepository auditLogRepository;

    private User createUser() {

        Company company =
                testDataFactory.createCompany();

        Role role =
                testDataFactory.createRole();

        Department department =
                testDataFactory.createDepartment(
                        company);

        return testDataFactory.createUser(
                company,
                role,
                department);
    }

    @Test
    void createAuditLogShouldPersistAuditLog()
            throws Exception {

        User user =
                createUser();

        String requestBody = """
        {
          "userId":"%s",
          "actionType":"CREATE",
          "entityType":"COMPANY",
          "entityId":"%s",
          "actionDetails":"Company created"
        }
        """.formatted(
                user.getUserId(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/audit-logs")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        assertTrue(
                auditLogRepository.count() > 0);
    }

    @Test
    void createAuditLogShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "userId":"%s",
          "actionType":"CREATE",
          "entityType":"COMPANY",
          "entityId":"%s",
          "actionDetails":"Company created"
        }
        """.formatted(
                UUID.randomUUID(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/audit-logs")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllAuditLogsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/audit-logs"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getAuditLogByIdShouldReturnAuditLog()
            throws Exception {

        User user =
                createUser();

        AuditLog auditLog =
                new AuditLog();

        auditLog.setUser(user);
        auditLog.setActionType("CREATE");
        auditLog.setEntityType("COMPANY");
        auditLog.setEntityId(
                UUID.randomUUID());
        auditLog.setActionDetails(
                "Created company");

        auditLog =
                auditLogRepository.save(
                        auditLog);

        mockMvc.perform(
                get("/api/v1/audit-logs/"
                        + auditLog.getAuditId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getAuditLogByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/audit-logs/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateAuditLogShouldReturnMethodNotAllowed()
            throws Exception {

        User user =
                createUser();

        AuditLog auditLog =
                new AuditLog();

        auditLog.setUser(user);
        auditLog.setActionType("CREATE");
        auditLog.setEntityType("COMPANY");
        auditLog.setEntityId(
                UUID.randomUUID());
        auditLog.setActionDetails(
                "Old Details");

        auditLog =
                auditLogRepository.save(
                        auditLog);

        String requestBody = """
        {
          "actionType":"UPDATE",
          "actionDetails":"Updated Details"
        }
        """;

        mockMvc.perform(
                put("/api/v1/audit-logs/"
                        + auditLog.getAuditId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isMethodNotAllowed());

        AuditLog current =
                auditLogRepository.findById(
                        auditLog.getAuditId())
                        .orElseThrow();

        assertEquals(
                "CREATE",
                current.getActionType());

        assertEquals(
                "Old Details",
                current.getActionDetails());
    }

    @Test
    void updateAuditLogShouldReturnMethodNotAllowedForUnknownId()
            throws Exception {

        String requestBody = """
        {
          "actionType":"UPDATE",
          "actionDetails":"Updated Details"
        }
        """;

        mockMvc.perform(
                put("/api/v1/audit-logs/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isMethodNotAllowed());
    }

    @Test
    void deleteAuditLogShouldReturnMethodNotAllowed()
            throws Exception {

        User user =
                createUser();

        AuditLog auditLog =
                new AuditLog();

        auditLog.setUser(user);
        auditLog.setActionType("CREATE");
        auditLog.setEntityType("COMPANY");
        auditLog.setEntityId(
                UUID.randomUUID());
        auditLog.setActionDetails(
                "Delete Test");

        auditLog =
                auditLogRepository.save(
                        auditLog);

        mockMvc.perform(
                delete("/api/v1/audit-logs/"
                        + auditLog.getAuditId()))
                .andExpect(
                        status().isMethodNotAllowed());

        assertTrue(
                auditLogRepository.findById(
                        auditLog.getAuditId())
                        .isPresent());
    }

    @Test
    void deleteAuditLogShouldReturnMethodNotAllowedForUnknownId()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/audit-logs/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isMethodNotAllowed());
    }
}