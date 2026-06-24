package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.ChipType;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.ChipRepository;
import com.semiconductor.backend.repository.ProductionBatchRepository;

import org.springframework.security.test.context.support.WithMockUser;

@WithMockUser(roles = "MANUFACTURER")
class ProductionBatchControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private ProductionBatchRepository productionBatchRepository;

    @Autowired
    private ChipRepository chipRepository;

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
                "BATCH_CHIP_" + System.nanoTime());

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

        batch.setChip(
                chip);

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

    @Test
    void createBatchShouldPersistBatch()
            throws Exception {

        Chip chip =
                createChip();

        User user =
                createUser();

        String requestBody = """
        {
          "chipId":"%s",
          "manufacturerCompanyId":"%s",
          "createdBy":"%s",
          "batchCode":"BATCH_%s",
          "quantity":1000
        }
        """.formatted(
                chip.getChipId(),
                chip.getManufacturerCompany()
                        .getCompanyId(),
                user.getUserId(),
                System.nanoTime());

        mockMvc.perform(
                post("/api/v1/batches")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        assertTrue(
                productionBatchRepository.count() > 0);
    }

    @Test
    void createBatchShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "chipId":"%s",
          "manufacturerCompanyId":"%s",
          "createdBy":"%s",
          "batchCode":"INVALID_BATCH",
          "quantity":1000
        }
        """.formatted(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/batches")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllBatchesShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/batches"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getBatchByIdShouldReturnData()
            throws Exception {

        ProductionBatch batch =
                createBatch();

        mockMvc.perform(
                get("/api/v1/batches/"
                        + batch.getBatchId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getBatchByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/batches/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateBatchShouldReturnData()
            throws Exception {

        ProductionBatch batch =
                createBatch();

        String requestBody = """
        {
          "quantity":500,
          "progressPercentage":50,
          "status":"ACTIVE"
        }
        """;

        mockMvc.perform(
                put("/api/v1/batches/"
                        + batch.getBatchId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void deleteBatchShouldMarkInactive()
            throws Exception {

        ProductionBatch batch =
                createBatch();

        mockMvc.perform(
                delete("/api/v1/batches/"
                        + batch.getBatchId()))
                .andExpect(
                        status().isOk());

        ProductionBatch updated =
                productionBatchRepository
                        .findById(
                                batch.getBatchId())
                        .orElseThrow();

        assertEquals(
                Status.INACTIVE,
                updated.getStatus());
    }

    @Test
    void getPagedBatchesShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/batches/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getBatchesByChipShouldReturnData()
            throws Exception {

        ProductionBatch batch =
                createBatch();

        mockMvc.perform(
                get("/api/v1/batches/chip/"
                        + batch.getChip()
                                .getChipId())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void startBatchShouldReturnData()
            throws Exception {

        ProductionBatch batch =
                createBatch();

        mockMvc.perform(
                put("/api/v1/batches/"
                        + batch.getBatchId()
                        + "/start"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void completeBatchShouldReturnData()
            throws Exception {

        ProductionBatch batch =
                createBatch();

        mockMvc.perform(
                put("/api/v1/batches/"
                        + batch.getBatchId()
                        + "/complete"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getBatchesByCompanyShouldReturnData()
            throws Exception {

        ProductionBatch batch =
                createBatch();

        mockMvc.perform(
                get("/api/v1/batches/company/"
                        + batch.getManufacturerCompany()
                                .getCompanyId())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }
}