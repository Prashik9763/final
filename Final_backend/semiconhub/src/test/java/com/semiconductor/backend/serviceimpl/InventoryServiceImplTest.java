package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateInventoryRequestDto;
import com.semiconductor.backend.dto.request.UpdateInventoryRequestDto;
import com.semiconductor.backend.dto.response.InventoryResponseDto;
import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Inventory;
import com.semiconductor.backend.repository.ChipRepository;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.InventoryRepository;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private ChipRepository chipRepository;

    @InjectMocks
    private InventoryServiceImpl service;

    @Test
    void createInventory_ShouldReturnResponse() {

        UUID companyId = UUID.randomUUID();
        UUID chipId = UUID.randomUUID();

        CreateInventoryRequestDto request =
                new CreateInventoryRequestDto();

        request.setDistributorCompanyId(companyId);
        request.setChipId(chipId);
        request.setWarehouseLocation("Warehouse A");

        Company company = new Company();
        company.setCompanyId(companyId);
        company.setCompanyName("Distributor");

        Chip chip = new Chip();
        chip.setChipId(chipId);
        chip.setChipName("AI Chip");

        Inventory inventory = new Inventory();

        inventory.setInventoryId(UUID.randomUUID());
        inventory.setDistributorCompany(company);
        inventory.setChip(chip);
        inventory.setWarehouseLocation("Warehouse A");

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(chipRepository.findById(chipId))
                .thenReturn(Optional.of(chip));

        when(inventoryRepository.save(any(Inventory.class)))
                .thenReturn(inventory);

        InventoryResponseDto response =
                service.createInventory(request);

        assertNotNull(response);

        assertEquals(
                "Warehouse A",
                response.getWarehouseLocation());
    }

    @Test
    void createInventory_WhenCompanyNotFound_ShouldThrowException() {

        UUID companyId = UUID.randomUUID();

        CreateInventoryRequestDto request =
                new CreateInventoryRequestDto();

        request.setDistributorCompanyId(companyId);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createInventory(request));
    }

    @Test
    void createInventory_WhenChipNotFound_ShouldThrowException() {

        UUID companyId = UUID.randomUUID();
        UUID chipId = UUID.randomUUID();

        Company company = new Company();
        company.setCompanyId(companyId);

        CreateInventoryRequestDto request =
                new CreateInventoryRequestDto();

        request.setDistributorCompanyId(companyId);
        request.setChipId(chipId);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(chipRepository.findById(chipId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createInventory(request));
    }

    @Test
    void getInventoryById_ShouldReturnResponse() {

        UUID inventoryId = UUID.randomUUID();

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Distributor");

        Chip chip = new Chip();
        chip.setChipId(UUID.randomUUID());
        chip.setChipName("AI Chip");

        Inventory inventory = new Inventory();

        inventory.setInventoryId(inventoryId);
        inventory.setDistributorCompany(company);
        inventory.setChip(chip);

        when(inventoryRepository.findById(inventoryId))
                .thenReturn(Optional.of(inventory));

        InventoryResponseDto response =
                service.getInventoryById(inventoryId);

        assertEquals(
                inventoryId,
                response.getInventoryId());
    }

    @Test
    void getInventoryById_WhenNotFound_ShouldThrowException() {

        UUID inventoryId = UUID.randomUUID();

        when(inventoryRepository.findById(inventoryId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getInventoryById(inventoryId));
    }

    @Test
    void updateInventory_ShouldUpdateFields() {

        UUID inventoryId = UUID.randomUUID();

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Distributor");

        Chip chip = new Chip();
        chip.setChipId(UUID.randomUUID());
        chip.setChipName("AI Chip");

        Inventory inventory = new Inventory();

        inventory.setInventoryId(inventoryId);
        inventory.setDistributorCompany(company);
        inventory.setChip(chip);

        UpdateInventoryRequestDto request =
                new UpdateInventoryRequestDto();

        request.setQuantity(100);
        request.setUnitPrice(
                BigDecimal.valueOf(50));

        when(inventoryRepository.findById(inventoryId))
                .thenReturn(Optional.of(inventory));

        when(inventoryRepository.save(any(Inventory.class)))
                .thenReturn(inventory);

        InventoryResponseDto response =
                service.updateInventory(
                        inventoryId,
                        request);

        assertEquals(
                100,
                response.getQuantity());

        assertEquals(
                BigDecimal.valueOf(50),
                response.getUnitPrice());
    }

    @Test
    void deleteInventory_ShouldCallRepository() {

        UUID inventoryId = UUID.randomUUID();

        when(inventoryRepository.existsById(inventoryId))
                .thenReturn(true);

        service.deleteInventory(inventoryId);

        verify(inventoryRepository)
                .deleteById(inventoryId);
    }

    @Test
    void deleteInventory_WhenNotFound_ShouldThrowException() {

        UUID inventoryId = UUID.randomUUID();

        when(inventoryRepository.existsById(inventoryId))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteInventory(inventoryId));
    }

    @Test
    void getAllInventories_ShouldReturnList() {

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Distributor");

        Chip chip = new Chip();
        chip.setChipId(UUID.randomUUID());
        chip.setChipName("AI Chip");

        Inventory inventory = new Inventory();

        inventory.setInventoryId(UUID.randomUUID());
        inventory.setDistributorCompany(company);
        inventory.setChip(chip);

        when(inventoryRepository.findAll())
                .thenReturn(List.of(inventory));

        assertEquals(
                1,
                service.getAllInventories().size());
    }

    @Test
    void getInventoryByCompany_ShouldReturnPage() {

        UUID companyId = UUID.randomUUID();

        Company company = new Company();
        company.setCompanyId(companyId);
        company.setCompanyName("Distributor");

        Chip chip = new Chip();
        chip.setChipId(UUID.randomUUID());
        chip.setChipName("AI Chip");

        Inventory inventory = new Inventory();

        inventory.setInventoryId(UUID.randomUUID());
        inventory.setDistributorCompany(company);
        inventory.setChip(chip);

        Page<Inventory> inventoryPage =
                new PageImpl<>(List.of(inventory));

        when(inventoryRepository.findByDistributorCompany_CompanyId(
                eq(companyId),
                any(Pageable.class)))
                        .thenReturn(inventoryPage);

        Page<InventoryResponseDto> response =
                service.getInventoryByCompany(
                        companyId,
                        0,
                        10);

        assertEquals(
                1,
                response.getTotalElements());
    }

    @Test
    void getInventoryByChip_ShouldReturnPage() {

        UUID chipId = UUID.randomUUID();

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Distributor");

        Chip chip = new Chip();
        chip.setChipId(chipId);
        chip.setChipName("AI Chip");

        Inventory inventory = new Inventory();

        inventory.setInventoryId(UUID.randomUUID());
        inventory.setDistributorCompany(company);
        inventory.setChip(chip);

        Page<Inventory> inventoryPage =
                new PageImpl<>(List.of(inventory));

        when(inventoryRepository.findByChip_ChipId(
                eq(chipId),
                any(Pageable.class)))
                        .thenReturn(inventoryPage);

        Page<InventoryResponseDto> response =
                service.getInventoryByChip(
                        chipId,
                        0,
                        10);

        assertEquals(
                1,
                response.getTotalElements());
    }

    @Test
    void getInventoryByStatus_ShouldReturnPage() {

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Distributor");

        Chip chip = new Chip();
        chip.setChipId(UUID.randomUUID());
        chip.setChipName("AI Chip");

        Inventory inventory = new Inventory();

        inventory.setInventoryId(UUID.randomUUID());
        inventory.setDistributorCompany(company);
        inventory.setChip(chip);
        inventory.setInventoryStatus("AVAILABLE");

        Page<Inventory> inventoryPage =
                new PageImpl<>(List.of(inventory));

        when(inventoryRepository.findByInventoryStatus(
                eq("AVAILABLE"),
                any(Pageable.class)))
                        .thenReturn(inventoryPage);

        Page<InventoryResponseDto> response =
                service.getInventoryByStatus(
                        "AVAILABLE",
                        0,
                        10);

        assertEquals(
                1,
                response.getTotalElements());
    }

    @Test
    void restockInventory_ShouldIncreaseQuantity() {

        UUID inventoryId = UUID.randomUUID();

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Distributor");

        Chip chip = new Chip();
        chip.setChipId(UUID.randomUUID());
        chip.setChipName("AI Chip");

        Inventory inventory = new Inventory();

        inventory.setInventoryId(inventoryId);
        inventory.setDistributorCompany(company);
        inventory.setChip(chip);
        inventory.setQuantity(100);

        when(inventoryRepository.findById(inventoryId))
                .thenReturn(Optional.of(inventory));

        when(inventoryRepository.save(any(Inventory.class)))
                .thenReturn(inventory);

        InventoryResponseDto response =
                service.restockInventory(
                        inventoryId,
                        50);

        assertEquals(
                150,
                response.getQuantity());
    }

    @Test
    void restockInventory_WhenNotFound_ShouldThrowException() {

        UUID inventoryId = UUID.randomUUID();

        when(inventoryRepository.findById(inventoryId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.restockInventory(
                        inventoryId,
                        50));
    }
}