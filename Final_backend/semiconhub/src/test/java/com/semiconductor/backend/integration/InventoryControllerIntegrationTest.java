package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Inventory;
import com.semiconductor.backend.enums.ChipType;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.ChipRepository;
import com.semiconductor.backend.repository.InventoryRepository;

import org.springframework.security.test.context.support.WithMockUser;

@WithMockUser(roles = "DISTRIBUTOR")
class InventoryControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ChipRepository chipRepository;

    private Chip createChip() {

        Company manufacturer =
                testDataFactory.createCompany();

        Chip chip =
                new Chip();

        chip.setManufacturerCompany(
                manufacturer);

        chip.setChipName(
                "CHIP_" + System.nanoTime());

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
                new BigDecimal("150.00"));

        chip.setStatus(
                Status.ACTIVE);

        return chipRepository.save(
                chip);
    }

    private Inventory createInventory() {

        Company distributor =
                testDataFactory.createCompany();

        Chip chip =
                createChip();

        Inventory inventory =
                new Inventory();

        inventory.setDistributorCompany(
                distributor);

        inventory.setChip(
                chip);

        inventory.setWarehouseLocation(
                "Warehouse A");

        inventory.setQuantity(
                500);

        inventory.setUnitPrice(
                new BigDecimal("200.00"));

        inventory.setInventoryStatus(
                "AVAILABLE");

        return inventoryRepository.save(
                inventory);
    }

    @Test
    void createInventoryShouldPersist()
            throws Exception {

        Company distributor =
                testDataFactory.createCompany();

        Chip chip =
                createChip();

        String requestBody = """
        {
          "distributorCompanyId":"%s",
          "chipId":"%s",
          "warehouseLocation":"Warehouse A",
          "quantity":500,
          "unitPrice":200.00,
          "inventoryStatus":"AVAILABLE"
        }
        """.formatted(
                distributor.getCompanyId(),
                chip.getChipId());

        mockMvc.perform(
                post("/api/v1/inventory")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isOk());

        assertTrue(
                inventoryRepository.count() > 0);
    }

    @Test
    void createInventoryShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "distributorCompanyId":"%s",
          "chipId":"%s",
          "warehouseLocation":"Warehouse A",
          "quantity":500,
          "unitPrice":200.00,
          "inventoryStatus":"AVAILABLE"
        }
        """.formatted(
                UUID.randomUUID(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/inventory")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllInventoriesShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/inventory"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getInventoryByIdShouldReturnData()
            throws Exception {

        Inventory inventory =
                createInventory();

        mockMvc.perform(
                get("/api/v1/inventory/"
                        + inventory.getInventoryId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getInventoryByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/inventory/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateInventoryShouldReturnData()
            throws Exception {

        Inventory inventory =
                createInventory();

        String requestBody = """
        {
          "warehouseLocation":"Warehouse B",
          "quantity":1000,
          "unitPrice":250.00,
          "inventoryStatus":"RESTOCKED"
        }
        """;

        mockMvc.perform(
                put("/api/v1/inventory/"
                        + inventory.getInventoryId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateInventoryShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "warehouseLocation":"Warehouse B",
          "quantity":1000,
          "unitPrice":250.00,
          "inventoryStatus":"RESTOCKED"
        }
        """;

        mockMvc.perform(
                put("/api/v1/inventory/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void deleteInventoryShouldExecute()
            throws Exception {

        Inventory inventory =
                createInventory();

        mockMvc.perform(
                delete("/api/v1/inventory/"
                        + inventory.getInventoryId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getPagedInventoryShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/inventory/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getInventoryByCompanyShouldReturnData()
            throws Exception {

        Inventory inventory =
                createInventory();

        mockMvc.perform(
                get("/api/v1/inventory/company/"
                        + inventory.getDistributorCompany()
                                .getCompanyId())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getInventoryByChipShouldReturnData()
            throws Exception {

        Inventory inventory =
                createInventory();

        mockMvc.perform(
                get("/api/v1/inventory/chip/"
                        + inventory.getChip()
                                .getChipId())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getInventoryByStatusShouldReturnData()
            throws Exception {

        createInventory();

        mockMvc.perform(
                get("/api/v1/inventory/status/AVAILABLE")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void restockInventoryShouldReturnData()
            throws Exception {

        Inventory inventory =
                createInventory();

        mockMvc.perform(
                put("/api/v1/inventory/"
                        + inventory.getInventoryId()
                        + "/restock")
                        .param(
                                "quantity",
                                "100"))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }
}