package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.enums.ChipType;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.ChipRepository;

import org.springframework.security.test.context.support.WithMockUser;

@WithMockUser(roles = "MANUFACTURER")
class ChipControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private ChipRepository chipRepository;

    private Chip createChip() {

        Company company =
                testDataFactory.createCompany();

        Chip chip =
                new Chip();

        chip.setManufacturerCompany(
                company);

        chip.setChipName(
                "TEST_CHIP_" + System.nanoTime());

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

    @Test
    void createChipShouldPersistChip()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        String chipName =
                "ASIC_TEST_" + System.nanoTime();

        String requestBody = """
        {
          "manufacturerCompanyId":"%s",
          "chipName":"%s",
          "chipType":"ASIC",
          "technologyNode":"28nm",
          "voltage":"1.2V",
          "packageType":"BGA",
          "stockQuantity":1000,
          "moq":100,
          "leadTime":"30 Days",
          "price":100.00
        }
        """.formatted(
                company.getCompanyId(),
                chipName);

        mockMvc.perform(
                post("/api/v1/chips")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andDo(print())
                .andExpect(
                        status().isOk());

        assertTrue(
                chipRepository.existsByChipName(
                        chipName));
    }



    @Test
    void createChipShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "manufacturerCompanyId":"%s",
          "chipName":"INVALID_CHIP_%s",
          "chipType":"ASIC",
          "stockQuantity":1000,
          "moq":100,
          "price":100.00
        }
        """.formatted(
                UUID.randomUUID(),
                System.nanoTime());

        mockMvc.perform(
                post("/api/v1/chips")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }









   

    @Test
    void getAllChipsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/chips"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getChipByIdShouldReturnChip()
            throws Exception {

        Chip chip =
                createChip();

        mockMvc.perform(
                get("/api/v1/chips/"
                        + chip.getChipId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getChipByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/chips/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateChipShouldUpdateData()
            throws Exception {

        Chip chip =
                createChip();

        String requestBody = """
        {
          "chipName":"UPDATED_CHIP",
          "stockQuantity":500,
          "moq":50,
          "price":250.00,
          "status":"ACTIVE"
        }
        """;

        mockMvc.perform(
                put("/api/v1/chips/"
                        + chip.getChipId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        Chip updated =
                chipRepository.findById(
                        chip.getChipId())
                        .orElseThrow();

        assertEquals(
                "UPDATED_CHIP",
                updated.getChipName());
    }

    @Test
    void updateChipShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "chipName":"UPDATED_CHIP",
          "stockQuantity":500,
          "moq":50,
          "price":250.00,
          "status":"ACTIVE"
        }
        """;

        mockMvc.perform(
                put("/api/v1/chips/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void deleteChipShouldMarkInactive()
            throws Exception {

        Chip chip =
                createChip();

        mockMvc.perform(
                delete("/api/v1/chips/"
                        + chip.getChipId()))
                .andExpect(
                        status().isOk());

        Chip deleted =
                chipRepository.findById(
                        chip.getChipId())
                        .orElseThrow();

        assertEquals(
                Status.INACTIVE,
                deleted.getStatus());
    }

    @Test
    void getPagedChipsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/chips/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void searchChipsShouldReturnData()
            throws Exception {

        createChip();

        mockMvc.perform(
                get("/api/v1/chips/search")
                        .param(
                                "keyword",
                                "TEST"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getChipsByCompanyShouldReturnData()
            throws Exception {

        Chip chip =
                createChip();

        mockMvc.perform(
                get("/api/v1/chips/company/"
                        + chip.getManufacturerCompany()
                                .getCompanyId())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getChipsByTypeShouldReturnData()
            throws Exception {

        createChip();

        mockMvc.perform(
                get("/api/v1/chips/type/ASIC")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getActiveChipsShouldReturnData()
            throws Exception {

        createChip();

        mockMvc.perform(
                get("/api/v1/chips/active"))
                .andExpect(
                        status().isOk());
    }
}