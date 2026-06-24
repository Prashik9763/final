package com.semiconductor.backend.serviceimpl;


import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateProductionBatchRequestDto;
import com.semiconductor.backend.dto.request.UpdateProductionBatchRequestDto;
import com.semiconductor.backend.dto.response.ProductionBatchResponseDto;
import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.ProductionBatch;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.ChipRepository;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.ProductionBatchRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.ManufacturerNotificationDispatcher;
import com.semiconductor.backend.service.ProductionBatchService;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional
public class ProductionBatchServiceImpl
        implements ProductionBatchService {

    private final ProductionBatchRepository batchRepository;
    private final ChipRepository chipRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final ManufacturerNotificationDispatcher notificationDispatcher;
    private final CurrentUserContextService currentUserContextService;

    public ProductionBatchServiceImpl(
            ProductionBatchRepository batchRepository,
            ChipRepository chipRepository,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            ManufacturerNotificationDispatcher notificationDispatcher,
            CurrentUserContextService currentUserContextService) {

        this.batchRepository = batchRepository;
        this.chipRepository = chipRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.notificationDispatcher = notificationDispatcher;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public ProductionBatchResponseDto createBatch(
            CreateProductionBatchRequestDto request) {

        if (batchRepository.existsByBatchCode(
                request.getBatchCode())) {

            throw new BadRequestException(
                    "Batch code already exists");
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

        Chip chip = currentUserContextService.isManufacturer()
                ? chipRepository.findByChipIdAndManufacturerCompany_CompanyId(request.getChipId(), company.getCompanyId())
                        .orElseThrow(() -> new ResourceNotFoundException("Chip not found"))
                : chipRepository.findById(request.getChipId())
                        .orElseThrow(() -> new ResourceNotFoundException("Chip not found"));

        User user =
                userRepository.findById(
                        request.getCreatedBy())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"));

        ProductionBatch batch =
                new ProductionBatch();

        batch.setChip(chip);
        batch.setManufacturerCompany(company);
        batch.setCreatedBy(user);
        batch.setBatchCode(request.getBatchCode());
        batch.setQuantity(request.getQuantity());
        batch.setProgressPercentage(0);
        batch.setStatus(Status.ACTIVE);

        ProductionBatch savedBatch = batchRepository.save(batch);
        notificationDispatcher.notifyManufacturerRoles(
                company.getCompanyId(),
                List.of("MANUFACTURER", "PRODUCTION", "QUALITY"),
                "New production batch created",
                "Batch " + savedBatch.getBatchCode() + " was created for " + chip.getChipName() + ".",
                "PRODUCTION");

        return mapToResponse(savedBatch);
    }

    @Override
    public ProductionBatchResponseDto getBatchById(
            UUID batchId) {

        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                throw new ResourceNotFoundException("Batch not found");
            }
            return mapToResponse(
                    batchRepository.findByBatchIdAndManufacturerCompany_CompanyId(batchId, companyId)
                            .orElseThrow(() -> new ResourceNotFoundException("Batch not found")));
        }

        return mapToResponse(
                batchRepository.findById(batchId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Batch not found")));
    }

    @Override
    public List<ProductionBatchResponseDto>
            getAllBatches() {

        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }
            return batchRepository.findByManufacturerCompany_CompanyId(companyId, Pageable.unpaged())
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }

        return batchRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProductionBatchResponseDto updateBatch(
            UUID batchId,
            UpdateProductionBatchRequestDto request) {

        ProductionBatch batch = findScopedBatch(batchId);

        if (request.getQuantity() != null)
            batch.setQuantity(request.getQuantity());

        if (request.getProgressPercentage() != null)
            batch.setProgressPercentage(
                    request.getProgressPercentage());

        if (request.getStatus() != null)
            batch.setStatus(request.getStatus());

        ProductionBatch savedBatch = batchRepository.save(batch);
        notificationDispatcher.notifyManufacturerRoles(
                savedBatch.getManufacturerCompany().getCompanyId(),
                List.of("MANUFACTURER", "PRODUCTION", "QUALITY"),
                "Production batch updated",
                "Batch " + savedBatch.getBatchCode() + " is now " + savedBatch.getProgressPercentage() + "% complete.",
                "PRODUCTION");

        return mapToResponse(savedBatch);
    }

    @Override
    public void deleteBatch(
            UUID batchId) {

        ProductionBatch batch = findScopedBatch(batchId);

        batch.setStatus(Status.INACTIVE);

        batchRepository.save(batch);
    }

    @Override
    public Page<ProductionBatchResponseDto> getBatches(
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
            return batchRepository.findByManufacturerCompany_CompanyId(companyId, pageable).map(this::mapToResponse);
        }

        return batchRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    public Page<ProductionBatchResponseDto> getBatchesByChip(
            UUID chipId,
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(page, size);

        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }
            return batchRepository.findByChip_ChipIdAndManufacturerCompany_CompanyId(chipId, companyId, pageable)
                    .map(this::mapToResponse);
        }

        return batchRepository
                .findByChip_ChipId(
                        chipId,
                        pageable)
                .map(this::mapToResponse);
    }

    private ProductionBatchResponseDto mapToResponse(
            ProductionBatch batch) {

        ProductionBatchResponseDto dto =
                new ProductionBatchResponseDto();

        dto.setBatchId(batch.getBatchId());
        dto.setBatchCode(batch.getBatchCode());

        dto.setChipId(
                batch.getChip().getChipId());

        dto.setChipName(
                batch.getChip().getChipName());

        dto.setManufacturerCompanyId(
                batch.getManufacturerCompany().getCompanyId());

        dto.setManufacturerCompanyName(
                batch.getManufacturerCompany().getCompanyName());

        dto.setCreatedBy(
                batch.getCreatedBy().getUserId());

        dto.setCreatedByName(
                batch.getCreatedBy().getFullName());

        dto.setQuantity(
                batch.getQuantity());

        dto.setProgressPercentage(
                batch.getProgressPercentage());

        dto.setStatus(
                batch.getStatus());

        return dto;
    }
    
    @Override
    public ProductionBatchResponseDto startBatch(
            UUID batchId) {

        ProductionBatch batch = findScopedBatch(batchId);

        batch.setProgressPercentage(0);
        batch.setStatus(Status.IN_PROGRESS);

        ProductionBatch savedBatch = batchRepository.save(batch);
        notificationDispatcher.notifyManufacturerRoles(
                savedBatch.getManufacturerCompany().getCompanyId(),
                List.of("MANUFACTURER", "PRODUCTION", "QUALITY"),
                "Production batch started",
                "Batch " + savedBatch.getBatchCode() + " has moved to in-progress.",
                "PRODUCTION");

        return mapToResponse(savedBatch);
    }

    @Override
    public ProductionBatchResponseDto completeBatch(
            UUID batchId) {

        ProductionBatch batch = findScopedBatch(batchId);

        batch.setProgressPercentage(100);
        batch.setStatus(Status.COMPLETED);

        ProductionBatch savedBatch = batchRepository.save(batch);
        notificationDispatcher.notifyManufacturerRoles(
                savedBatch.getManufacturerCompany().getCompanyId(),
                List.of("MANUFACTURER", "PRODUCTION", "QUALITY"),
                "Production batch completed",
                "Batch " + savedBatch.getBatchCode() + " is complete and ready for next steps.",
                "PRODUCTION");

        return mapToResponse(savedBatch);
    }

    @Override
    public Page<ProductionBatchResponseDto> getBatchesByCompany(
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

        return batchRepository
                .findByManufacturerCompany_CompanyId(
                        companyId,
                        pageable)
                .map(this::mapToResponse);
    }

    private ProductionBatch findScopedBatch(UUID batchId) {
        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                throw new ResourceNotFoundException("Batch not found");
            }
            return batchRepository.findByBatchIdAndManufacturerCompany_CompanyId(batchId, companyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));
        }

        return batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));
    }
}


