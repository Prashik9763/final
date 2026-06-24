package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.ProductionBatch;
import com.semiconductor.backend.entity.ProductionEvent;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.ChipType;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.ChipRepository;
import com.semiconductor.backend.repository.ProductionBatchRepository;
import com.semiconductor.backend.repository.ProductionEventRepository;

import org.springframework.security.test.context.support.WithMockUser;

@WithMockUser(roles = "MANUFACTURER")
class ProductionEventControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private ProductionEventRepository
            productionEventRepository;

    @Autowired
    private ProductionBatchRepository
            productionBatchRepository;

    @Autowired
    private ChipRepository
            chipRepository;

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

    private Chip createChip() {

        Company company =
                testDataFactory.createCompany();

        Chip chip =
                new Chip();

        chip.setManufacturerCompany(
                company);

        chip.setChipName(
                "EVENT_CHIP_" + System.nanoTime());

        chip.setChipType(
                ChipType.ASIC);

        chip.setTechnologyNode(
                "28nm");

        chip.setVoltage(
                "1.2V");

        chip.setPackageType(
                "BGA");

        chip.setStockQuantity(
                1000);

        chip.setMoq(
                100);

        chip.setLeadTime(
                "30 Days");

        chip.setPrice(
                new BigDecimal("100.00"));

        chip.setStatus(
                Status.ACTIVE);

        return chipRepository.save(
                chip);
    }

    private ProductionBatch createBatch() {

        Chip chip =
                createChip();

        User user =
                createUser();

        ProductionBatch batch =
                new ProductionBatch();

        batch.setChip(chip);

        batch.setManufacturerCompany(
                chip.getManufacturerCompany());

        batch.setCreatedBy(
                user);

        batch.setBatchCode(
                "BATCH_" + System.nanoTime());

        batch.setQuantity(
                1000);

        batch.setProgressPercentage(
                0);

        batch.setStatus(
                Status.ACTIVE);

        return productionBatchRepository
                .save(batch);
    }

    private ProductionEvent createEvent() {

        ProductionBatch batch =
                createBatch();

        ProductionEvent event =
                new ProductionEvent();

        event.setBatch(batch);

        event.setEventDescription(
                "Production Started");

        return productionEventRepository
                .save(event);
    }

    @Test
    void createEventShouldPersist()
            throws Exception {

        ProductionBatch batch =
                createBatch();

        String requestBody = """
        {
          "batchId":"%s",
          "eventDescription":"Wafer fabrication started"
        }
        """.formatted(
                batch.getBatchId());

        mockMvc.perform(
                post("/api/v1/production-events")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        assertTrue(
                productionEventRepository.count() > 0);
    }

    @Test
    void createEventShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "batchId":"%s",
          "eventDescription":"Invalid Batch"
        }
        """.formatted(
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/production-events")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllEventsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/production-events"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getEventByIdShouldReturnData()
            throws Exception {

        ProductionEvent event =
                createEvent();

        mockMvc.perform(
                get("/api/v1/production-events/"
                        + event.getEventId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getEventByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/production-events/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateEventShouldReturnData()
            throws Exception {

        ProductionEvent event =
                createEvent();

        String requestBody = """
        {
          "eventDescription":"Assembly Completed"
        }
        """;

        mockMvc.perform(
                put("/api/v1/production-events/"
                        + event.getEventId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateEventShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "eventDescription":"Updated Event"
        }
        """;

        mockMvc.perform(
                put("/api/v1/production-events/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void deleteEventShouldExecute()
            throws Exception {

        ProductionEvent event =
                createEvent();

        mockMvc.perform(
                delete("/api/v1/production-events/"
                        + event.getEventId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getPagedEventsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/production-events/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getEventsByBatchShouldReturnData()
            throws Exception {

        ProductionEvent event =
                createEvent();

        mockMvc.perform(
                get("/api/v1/production-events/batch/"
                        + event.getBatch()
                                .getBatchId())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }
}