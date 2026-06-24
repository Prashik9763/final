package com.semiconductor.backend.serviceimpl;


import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateChipRequestDto;
import com.semiconductor.backend.dto.request.UpdateChipRequestDto;
import com.semiconductor.backend.dto.response.ChipResponseDto;
import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.enums.ChipType;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.ChipRepository;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.service.ChipService;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ChipServiceImpl
        implements ChipService {

    private final ChipRepository chipRepository;
    private final CompanyRepository companyRepository;
    private final CurrentUserContextService currentUserContextService;

    public ChipServiceImpl(
            ChipRepository chipRepository,
            CompanyRepository companyRepository,
            CurrentUserContextService currentUserContextService) {

        this.chipRepository = chipRepository;
        this.companyRepository = companyRepository;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public ChipResponseDto createChip(
            CreateChipRequestDto request) {

        if (chipRepository.existsByChipName(
                request.getChipName())) {

            throw new BadRequestException(
                    "Chip already exists");
        }
        
        
        if (request.getMoq() > request.getStockQuantity()) {

            throw new BadRequestException(
                    "MOQ cannot be greater than stock quantity");
        }

        Company company =
                companyRepository.findById(
                        request.getManufacturerCompanyId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Company not found"));

        if (currentUserContextService.isManufacturer()) {
            UUID currentCompanyId = currentUserContextService.getCurrentCompanyId();
            if (currentCompanyId == null || !currentCompanyId.equals(company.getCompanyId())) {
                throw new ResourceNotFoundException("Company not found");
            }
        }

        Chip chip = new Chip();

        chip.setManufacturerCompany(company);
        chip.setChipName(request.getChipName());
        chip.setChipType(request.getChipType());
        chip.setTechnologyNode(request.getTechnologyNode());
        chip.setVoltage(request.getVoltage());
        chip.setPackageType(request.getPackageType());
        chip.setStockQuantity(request.getStockQuantity());
        chip.setMoq(request.getMoq());
        chip.setLeadTime(request.getLeadTime());
        chip.setPrice(request.getPrice());
        chip.setStatus(Status.ACTIVE);

        return mapToResponse(
                chipRepository.save(chip));
    }

    @Override
    public ChipResponseDto getChipById(
            UUID chipId) {

        return mapToResponse(findScopedChip(chipId));
    }

    @Override
    public List<ChipResponseDto> getAllChips() {

        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }
            return chipRepository.findByManufacturerCompany_CompanyIdAndStatus(companyId, Status.ACTIVE)
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }

        return chipRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ChipResponseDto updateChip(
            UUID chipId,
            UpdateChipRequestDto request) {

        Chip chip = findScopedChip(chipId);

        if (request.getChipName() != null)
            chip.setChipName(request.getChipName());

        if (request.getChipType() != null)
            chip.setChipType(request.getChipType());

        if (request.getTechnologyNode() != null)
            chip.setTechnologyNode(request.getTechnologyNode());

        if (request.getVoltage() != null)
            chip.setVoltage(request.getVoltage());

        if (request.getPackageType() != null)
            chip.setPackageType(request.getPackageType());

        if (request.getStockQuantity() != null)
            chip.setStockQuantity(request.getStockQuantity());

        if (request.getMoq() != null)
            chip.setMoq(request.getMoq());

        if (request.getLeadTime() != null)
            chip.setLeadTime(request.getLeadTime());

        if (request.getPrice() != null)
            chip.setPrice(request.getPrice());

        if (request.getStatus() != null)
            chip.setStatus(request.getStatus());

        return mapToResponse(
                chipRepository.save(chip));
    }

    @Override
    public void deleteChip(UUID chipId) {

        Chip chip = findScopedChip(chipId);

        chip.setStatus(Status.INACTIVE);

        chipRepository.save(chip);
    }

    @Override
    public Page<ChipResponseDto> getChips(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort =
                direction.equalsIgnoreCase("desc")
                        ? Sort.by(sortBy).descending()
                        : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(page, size, sort);

        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }
            return chipRepository.findByManufacturerCompany_CompanyIdAndStatus(companyId, Status.ACTIVE, pageable)
                    .map(this::mapToResponse);
        }

        return chipRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<ChipResponseDto> searchChips(
            String keyword,
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(page, size);

        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }
            if (keyword == null || keyword.isBlank()) {
                return chipRepository.findByManufacturerCompany_CompanyIdAndStatus(companyId, Status.ACTIVE, pageable)
                        .map(this::mapToResponse);
            }
            return chipRepository.findByManufacturerCompany_CompanyIdAndStatusAndChipNameContainingIgnoreCase(
                            companyId,
                            Status.ACTIVE,
                            keyword,
                            pageable)
                    .map(this::mapToResponse);
        }

        return chipRepository
                .findByChipNameContainingIgnoreCase(
                        keyword,
                        pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<ChipResponseDto> getChipsByCompany(
            UUID companyId,
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(page, size);

        if (currentUserContextService.isManufacturer()) {
            UUID currentCompanyId = currentUserContextService.getCurrentCompanyId();
            if (currentCompanyId == null || !currentCompanyId.equals(companyId)) {
                return Page.empty(pageable);
            }
        }

        return chipRepository
                .findByManufacturerCompany_CompanyIdAndStatus(
                        companyId,
                        Status.ACTIVE,
                        pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<ChipResponseDto> getMarketplaceChips(String keyword, ChipType chipType, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return chipRepository.findMarketplaceChips(keyword, chipType, pageable)
                .map(this::mapToResponse);
    }

    private ChipResponseDto mapToResponse(
            Chip chip) {

        ChipResponseDto dto =
                new ChipResponseDto();

        dto.setChipId(chip.getChipId());
        dto.setManufacturerCompanyId(
                chip.getManufacturerCompany().getCompanyId());
        dto.setManufacturerCompanyName(
                chip.getManufacturerCompany().getCompanyName());
        dto.setChipName(chip.getChipName());
        dto.setChipType(chip.getChipType());
        dto.setTechnologyNode(chip.getTechnologyNode());
        dto.setVoltage(chip.getVoltage());
        dto.setPackageType(chip.getPackageType());
        dto.setStockQuantity(chip.getStockQuantity());
        dto.setMoq(chip.getMoq());
        dto.setLeadTime(chip.getLeadTime());
        dto.setPrice(chip.getPrice());
        dto.setStatus(chip.getStatus());

        return dto;
    }
    
    @Override
    public Page<ChipResponseDto> getChipsByType(
            ChipType chipType,
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(page, size);

        return chipRepository
                .findByChipType(
                        chipType,
                        pageable)
                .map(this::mapToResponse);
    }

    @Override
    public List<ChipResponseDto> getActiveChips() {

        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }
            return chipRepository
                    .findByManufacturerCompany_CompanyIdAndStatus(
                            companyId,
                            Status.ACTIVE)
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }

        return chipRepository
                .findByStatus(
                        Status.ACTIVE)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Chip findScopedChip(UUID chipId) {
        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                throw new ResourceNotFoundException("Chip not found");
            }
            return chipRepository.findByChipIdAndManufacturerCompany_CompanyId(chipId, companyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Chip not found"));
        }

        return chipRepository.findById(chipId)
                .orElseThrow(() -> new ResourceNotFoundException("Chip not found"));
    }
}
