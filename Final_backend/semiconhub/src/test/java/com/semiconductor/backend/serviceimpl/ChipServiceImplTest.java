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

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateChipRequestDto;
import com.semiconductor.backend.dto.request.UpdateChipRequestDto;
import com.semiconductor.backend.dto.response.ChipResponseDto;
import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.repository.ChipRepository;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.serviceimpl.ChipServiceImpl;

@ExtendWith(MockitoExtension.class)
class ChipServiceImplTest {

    @Mock
    private ChipRepository chipRepository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private ChipServiceImpl service;

    @Test
    void createChip_ShouldReturnResponse() {

        UUID companyId = UUID.randomUUID();

        CreateChipRequestDto request =
                new CreateChipRequestDto();

        request.setManufacturerCompanyId(companyId);
        request.setChipName("AI Chip");
        request.setMoq(100);
        request.setStockQuantity(1000);

        Company company = new Company();
        company.setCompanyId(companyId);
        company.setCompanyName("TSMC");

        Chip chip = new Chip();
        chip.setChipId(UUID.randomUUID());
        chip.setManufacturerCompany(company);
        chip.setChipName("AI Chip");

        when(chipRepository.existsByChipName("AI Chip"))
                .thenReturn(false);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(chipRepository.save(any(Chip.class)))
                .thenReturn(chip);

        ChipResponseDto response =
                service.createChip(request);

        assertNotNull(response);
        assertEquals(
                "AI Chip",
                response.getChipName());
    }

    @Test
    void createChip_WhenChipAlreadyExists_ShouldThrowException() {

        CreateChipRequestDto request =
                new CreateChipRequestDto();

        request.setChipName("AI Chip");

        when(chipRepository.existsByChipName("AI Chip"))
                .thenReturn(true);

        assertThrows(
                BadRequestException.class,
                () -> service.createChip(request));
    }

    @Test
    void createChip_WhenCompanyNotFound_ShouldThrowException() {

        UUID companyId = UUID.randomUUID();

        CreateChipRequestDto request =
                new CreateChipRequestDto();

        request.setManufacturerCompanyId(companyId);
        request.setChipName("AI Chip");
        request.setMoq(100);
        request.setStockQuantity(1000);

        when(chipRepository.existsByChipName("AI Chip"))
                .thenReturn(false);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createChip(request));
    }

    @Test
    void getChipById_ShouldReturnResponse() {

        UUID chipId = UUID.randomUUID();

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());

        Chip chip = new Chip();
        chip.setChipId(chipId);
        chip.setManufacturerCompany(company);

        when(chipRepository.findById(chipId))
                .thenReturn(Optional.of(chip));

        ChipResponseDto response =
                service.getChipById(chipId);

        assertEquals(
                chipId,
                response.getChipId());
    }

    @Test
    void getChipById_WhenNotFound_ShouldThrowException() {

        UUID chipId = UUID.randomUUID();

        when(chipRepository.findById(chipId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getChipById(chipId));
    }

    @Test
    void updateChip_ShouldUpdateFields() {

        UUID chipId = UUID.randomUUID();

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());

        Chip chip = new Chip();
        chip.setChipId(chipId);
        chip.setManufacturerCompany(company);

        UpdateChipRequestDto request =
                new UpdateChipRequestDto();

        request.setChipName("Updated Chip");
        request.setPrice(
                BigDecimal.valueOf(250));

        when(chipRepository.findById(chipId))
                .thenReturn(Optional.of(chip));

        when(chipRepository.save(any(Chip.class)))
                .thenReturn(chip);

        ChipResponseDto response =
                service.updateChip(
                        chipId,
                        request);

        assertEquals(
                "Updated Chip",
                response.getChipName());

        assertEquals(
                BigDecimal.valueOf(250),
                response.getPrice());
    }

    @Test
    void deleteChip_ShouldSetInactiveStatus() {

        UUID chipId = UUID.randomUUID();

        Chip chip = new Chip();

        when(chipRepository.findById(chipId))
                .thenReturn(Optional.of(chip));

        service.deleteChip(chipId);

        verify(chipRepository)
                .save(chip);
    }

    @Test
    void deleteChip_WhenNotFound_ShouldThrowException() {

        UUID chipId = UUID.randomUUID();

        when(chipRepository.findById(chipId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteChip(chipId));
    }

    @Test
    void getAllChips_ShouldReturnList() {

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());

        Chip chip = new Chip();
        chip.setChipId(UUID.randomUUID());
        chip.setManufacturerCompany(company);

        when(chipRepository.findAll())
                .thenReturn(List.of(chip));

        List<ChipResponseDto> result =
                service.getAllChips();

        assertEquals(
                1,
                result.size());
    }
}