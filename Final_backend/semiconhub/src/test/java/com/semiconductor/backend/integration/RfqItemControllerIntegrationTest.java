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
import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.entity.RfqItem;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.RfqItemRepository;

@Transactional
class RfqItemControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private RfqItemRepository rfqItemRepository;

    private Rfq rfq;

    private Chip chip;

    private UUID rfqItemId;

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

        Requirement requirement =
                testDataFactory.createRequirement(
                        buyer,
                        user);

        rfq =
                testDataFactory.createRfq(
                        requirement,
                        buyer,
                        supplier);

        chip =
                testDataFactory.createChip(
                        supplier);

        RfqItem rfqItem =
                new RfqItem();

        rfqItem.setRfq(
                rfq);

        rfqItem.setChip(
                chip);

        rfqItem.setQuantity(
                100);

        rfqItem.setExpectedPrice(
                new BigDecimal("5000"));

        rfqItem =
                rfqItemRepository.save(
                        rfqItem);

        rfqItemId =
                rfqItem.getRfqItemId();
    }

    @Test
    void createRfqItemShouldExecute()
            throws Exception {

        String requestBody = """
        {
          "rfqId":"%s",
          "chipId":"%s",
          "quantity":200,
          "expectedPrice":8000
        }
        """.formatted(
                rfq.getRfqId(),
                chip.getChipId());

        mockMvc.perform(
                post("/api/v1/rfq-items")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getRfqItemByIdShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/rfq-items/"
                        + rfqItemId))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getAllRfqItemsShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/rfq-items"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateRfqItemShouldExecute()
            throws Exception {

        String requestBody = """
        {
          "quantity":500,
          "expectedPrice":12000
        }
        """;

        mockMvc.perform(
                put("/api/v1/rfq-items/"
                        + rfqItemId)
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void deleteRfqItemShouldExecute()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/rfq-items/"
                        + rfqItemId))
                .andExpect(
                        status().isOk());
    }
}