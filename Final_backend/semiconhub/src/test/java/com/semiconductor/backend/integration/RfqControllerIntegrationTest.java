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
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;

import org.springframework.security.test.context.support.WithMockUser;

@Transactional
@WithMockUser(roles = "BUYER")
class RfqControllerIntegrationTest
        extends BaseIntegrationTest {

    private Company buyer;

    private Company supplier;

    private Requirement requirement;

    private Rfq rfq;

    private UUID rfqId;

    @BeforeEach
    void setup() {

        buyer =
                testDataFactory.createCompany();

        supplier =
                testDataFactory.createCompany();

        Role role =
                testDataFactory.createRole();

        Department department =
                testDataFactory.createDepartment(
                        buyer);

        User user =
                testDataFactory.createUser(
                        buyer,
                        role,
                        department);

        requirement =
                testDataFactory.createRequirement(
                        buyer,
                        user);

        rfq =
                testDataFactory.createRfq(
                        requirement,
                        buyer,
                        supplier);

        rfqId =
                rfq.getRfqId();
    }

    @Test
    void createRfqShouldExecute()
            throws Exception {

        String requestBody = """
        {
          "requirementId":"%s",
          "buyerCompanyId":"%s",
          "supplierCompanyId":"%s",
          "rfqType":"SEMICONDUCTOR",
          "priority":"HIGH"
        }
        """.formatted(
                requirement.getRequirementId(),
                buyer.getCompanyId(),
                supplier.getCompanyId());

        mockMvc.perform(
                post("/api/v1/rfqs")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getRfqByIdShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/rfqs/"
                        + rfqId))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getAllRfqsShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/rfqs"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateRfqShouldExecute()
            throws Exception {

        String requestBody = """
        {
          "rfqType":"UPDATED_RFQ",
          "priority":"MEDIUM",
          "status":"UNDER_REVIEW"
        }
        """;

        mockMvc.perform(
                put("/api/v1/rfqs/"
                        + rfqId)
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void deleteRfqShouldExecute()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/rfqs/"
                        + rfqId))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getRfqsPagedShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/rfqs/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void submitRfqShouldExecute()
            throws Exception {

        mockMvc.perform(
                put("/api/v1/rfqs/"
                        + rfqId
                        + "/submit"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void cancelRfqShouldExecute()
            throws Exception {

        mockMvc.perform(
                put("/api/v1/rfqs/"
                        + rfqId
                        + "/cancel"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getStatusShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/rfqs/"
                        + rfqId
                        + "/status"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getHistoryShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/rfqs/history"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void searchRfqsShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/rfqs/search")
                        .param(
                                "keyword",
                                "SEMICONDUCTOR"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getResponsesShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/rfqs/"
                        + rfqId
                        + "/responses"))
                .andExpect(
                        status().isOk());
    }
}