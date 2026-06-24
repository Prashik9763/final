package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateProductionBatchRequestDto;
import com.semiconductor.backend.dto.request.UpdateProductionBatchRequestDto;
import com.semiconductor.backend.dto.response.ProductionBatchResponseDto;
import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.ProductionBatch;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.ChipRepository;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.ProductionBatchRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.serviceimpl.ProductionBatchServiceImpl;

@ExtendWith(MockitoExtension.class)
class ProductionBatchServiceImplTest {

    @Mock
    private ProductionBatchRepository batchRepository;

    @Mock
    private ChipRepository chipRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProductionBatchServiceImpl service;

    @Test
    void createBatch_ShouldReturnResponse() {

        UUID chipId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        CreateProductionBatchRequestDto request =
                new CreateProductionBatchRequestDto();

        request.setChipId(chipId);
        request.setManufacturerCompanyId(companyId);
        request.setCreatedBy(userId);
        request.setBatchCode("BATCH001");

        Chip chip = new Chip();
        chip.setChipId(chipId);
        chip.setChipName("AI Chip");

        Company company = new Company();
        company.setCompanyId(companyId);
        company.setCompanyName("TSMC");

        User user = new User();
        user.setUserId(userId);
        user.setFullName("Admin");

        ProductionBatch batch =
                new ProductionBatch();

        batch.setBatchId(UUID.randomUUID());
        batch.setBatchCode("BATCH001");
        batch.setChip(chip);
        batch.setManufacturerCompany(company);
        batch.setCreatedBy(user);

        when(batchRepository.existsByBatchCode("BATCH001"))
                .thenReturn(false);

        when(chipRepository.findById(chipId))
                .thenReturn(Optional.of(chip));

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(batchRepository.save(any(ProductionBatch.class)))
                .thenReturn(batch);

        ProductionBatchResponseDto response =
                service.createBatch(request);

        assertNotNull(response);
        assertEquals(
                "BATCH001",
                response.getBatchCode());
    }

    @Test
    void createBatch_WhenBatchCodeExists_ShouldThrowException() {

        CreateProductionBatchRequestDto request =
                new CreateProductionBatchRequestDto();

        request.setBatchCode("BATCH001");

        when(batchRepository.existsByBatchCode("BATCH001"))
                .thenReturn(true);

        assertThrows(
                BadRequestException.class,
                () -> service.createBatch(request));
    }

    @Test
    void createBatch_WhenChipNotFound_ShouldThrowException() {

        UUID chipId = UUID.randomUUID();

        CreateProductionBatchRequestDto request =
                new CreateProductionBatchRequestDto();

        request.setChipId(chipId);
        request.setBatchCode("BATCH001");

        when(batchRepository.existsByBatchCode("BATCH001"))
                .thenReturn(false);

        when(chipRepository.findById(chipId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createBatch(request));
    }

    @Test
    void getBatchById_ShouldReturnResponse() {

        UUID batchId = UUID.randomUUID();

        Chip chip = new Chip();
        chip.setChipId(UUID.randomUUID());

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());

        User user = new User();
        user.setUserId(UUID.randomUUID());

        ProductionBatch batch =
                new ProductionBatch();

        batch.setBatchId(batchId);
        batch.setChip(chip);
        batch.setManufacturerCompany(company);
        batch.setCreatedBy(user);

        when(batchRepository.findById(batchId))
                .thenReturn(Optional.of(batch));

        ProductionBatchResponseDto response =
                service.getBatchById(batchId);

        assertEquals(
                batchId,
                response.getBatchId());
    }

    @Test
    void getBatchById_WhenNotFound_ShouldThrowException() {

        UUID batchId = UUID.randomUUID();

        when(batchRepository.findById(batchId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getBatchById(batchId));
    }

    @Test
    void updateBatch_ShouldUpdateFields() {

        UUID batchId = UUID.randomUUID();

        Chip chip = new Chip();
        chip.setChipId(UUID.randomUUID());

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());

        User user = new User();
        user.setUserId(UUID.randomUUID());

        ProductionBatch batch =
                new ProductionBatch();

        batch.setBatchId(batchId);
        batch.setChip(chip);
        batch.setManufacturerCompany(company);
        batch.setCreatedBy(user);

        UpdateProductionBatchRequestDto request =
                new UpdateProductionBatchRequestDto();

        request.setQuantity(1000);
        request.setProgressPercentage(75);

        when(batchRepository.findById(batchId))
                .thenReturn(Optional.of(batch));

        when(batchRepository.save(any(ProductionBatch.class)))
                .thenReturn(batch);

        ProductionBatchResponseDto response =
                service.updateBatch(
                        batchId,
                        request);

        assertEquals(
                1000,
                response.getQuantity());

        assertEquals(
                75,
                response.getProgressPercentage());
    }

    @Test
    void deleteBatch_ShouldSaveInactiveBatch() {

        UUID batchId = UUID.randomUUID();

        ProductionBatch batch =
                new ProductionBatch();

        when(batchRepository.findById(batchId))
                .thenReturn(Optional.of(batch));

        service.deleteBatch(batchId);

        verify(batchRepository)
                .save(batch);
    }

    @Test
    void deleteBatch_WhenNotFound_ShouldThrowException() {

        UUID batchId = UUID.randomUUID();

        when(batchRepository.findById(batchId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteBatch(batchId));
    }

    @Test
    void getAllBatches_ShouldReturnList() {

        Chip chip = new Chip();
        chip.setChipId(UUID.randomUUID());

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());

        User user = new User();
        user.setUserId(UUID.randomUUID());

        ProductionBatch batch =
                new ProductionBatch();

        batch.setBatchId(UUID.randomUUID());
        batch.setChip(chip);
        batch.setManufacturerCompany(company);
        batch.setCreatedBy(user);

        when(batchRepository.findAll())
                .thenReturn(List.of(batch));

        List<ProductionBatchResponseDto> result =
                service.getAllBatches();

        assertEquals(
                1,
                result.size());
    }
}