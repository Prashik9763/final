package com.semiconductor.backend.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Quotation;
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.QuotationStatus;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.QuotationRepository;

@Transactional
class QuotationControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private QuotationRepository quotationRepository;

    private UUID quotationId;

    private UUID rfqId;

    private UUID userId;

    @BeforeEach
    void setup() {

        Company buyer =
                testDataFactory.createCompany();

        Company supplier =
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

        userId =
                user.getUserId();

        Requirement requirement =
                testDataFactory.createRequirement(
                        buyer,
                        user);

        Rfq rfq =
                testDataFactory.createRfq(
                        requirement,
                        buyer,
                        supplier);

        rfqId =
                rfq.getRfqId();

        Quotation quotation =
                new Quotation();

        quotation.setRfq(rfq);

        quotation.setQuotedBy(user);

        quotation.setQuotedPrice(
                new BigDecimal("1000"));

        quotation.setEstimatedDelivery(
                "15 Days");

        quotation.setRemarks(
                "Initial Quote");

        quotation.setStatus(
                Status.ACTIVE);

        quotation.setQuotationStatus(
                QuotationStatus.DRAFT);

        quotation =
                quotationRepository.save(
                        quotation);

        quotationId =
                quotation.getQuotationId();
    }

    @Test
    void createQuotationShouldExecute()
            throws Exception {

        String requestBody = """
        {
          "rfqId":"%s",
          "quotedBy":"%s",
          "quotedPrice":1500,
          "estimatedDelivery":"20 Days",
          "remarks":"New Quotation"
        }
        """
        .formatted(
                rfqId,
                userId);

        mockMvc.perform(
                post("/api/v1/quotations")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getQuotationByIdShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/quotations/"
                        + quotationId))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getAllQuotationsShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/quotations"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateQuotationShouldExecute()
            throws Exception {

        String requestBody = """
        {
          "quotedPrice":2000,
          "estimatedDelivery":"25 Days",
          "remarks":"Updated Quote",
          "status":"ACTIVE"
        }
        """;

        mockMvc.perform(
                put("/api/v1/quotations/"
                        + quotationId)
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void deleteQuotationShouldExecute()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/quotations/"
                        + quotationId))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getQuotationsPagedShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/quotations/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void submitQuotationShouldExecute()
            throws Exception {

        mockMvc.perform(
                put("/api/v1/quotations/"
                        + quotationId
                        + "/submit"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void approveQuotationShouldExecute()
            throws Exception {

        mockMvc.perform(
                put("/api/v1/quotations/"
                        + quotationId
                        + "/approve"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void rejectQuotationShouldExecute()
            throws Exception {

        mockMvc.perform(
                put("/api/v1/quotations/"
                        + quotationId
                        + "/reject"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getQuotationsByRfqShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/quotations/rfq/"
                        + rfqId))
                .andExpect(
                        status().isOk());
    }
}