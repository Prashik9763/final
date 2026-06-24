package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import com.semiconductor.backend.service.InventoryService;

@Service
@Transactional
public class InventoryServiceImpl
        implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final CompanyRepository companyRepository;
    private final ChipRepository chipRepository;
    private final CurrentUserContextService currentUserContextService;

    public InventoryServiceImpl(
            InventoryRepository inventoryRepository,
            CompanyRepository companyRepository,
            ChipRepository chipRepository,
            CurrentUserContextService currentUserContextService) {

        this.inventoryRepository = inventoryRepository;
        this.companyRepository = companyRepository;
        this.chipRepository = chipRepository;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public InventoryResponseDto createInventory(
            CreateInventoryRequestDto request) {

        Company company = resolveCompanyForCurrentUser(
                request.getDistributorCompanyId());

        Chip chip =
                chipRepository.findById(
                        request.getChipId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Chip not found"));

        Inventory inventory = new Inventory();
        inventory.setDistributorCompany(company);
        inventory.setChip(chip);
        inventory.setWarehouseLocation(request.getWarehouseLocation());
        inventory.setQuantity(request.getQuantity());
        inventory.setUnitPrice(request.getUnitPrice());
        inventory.setInventoryStatus(determineInventoryStatus(request.getQuantity()));
        inventory.setImageUrl(request.getImageUrl());

        return mapToResponse(inventoryRepository.save(inventory));
    }

    @Override
    public InventoryResponseDto getInventoryById(
            UUID inventoryId) {

        return mapToResponse(
                findScopedInventoryById(inventoryId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Inventory not found")));
    }

    @Override
    public List<InventoryResponseDto> getAllInventories() {
        if (currentUserContextService.isDistributor()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }

            return inventoryRepository
                    .findByDistributorCompany_CompanyId(companyId, Pageable.unpaged())
                    .getContent()
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }

        return inventoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public InventoryResponseDto updateInventory(
            UUID inventoryId,
            UpdateInventoryRequestDto request) {

        Inventory inventory =
                findScopedInventoryById(inventoryId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Inventory not found"));

        if (request.getWarehouseLocation() != null) {
            inventory.setWarehouseLocation(request.getWarehouseLocation());
        }
        if (request.getQuantity() != null) {
            inventory.setQuantity(request.getQuantity());
        }
        if (request.getUnitPrice() != null) {
            inventory.setUnitPrice(request.getUnitPrice());
        }
        if (request.getImageUrl() != null) {
            inventory.setImageUrl(request.getImageUrl());
        }

        inventory.setInventoryStatus(determineInventoryStatus(inventory.getQuantity()));

        return mapToResponse(inventoryRepository.save(inventory));
    }

    @Override
    public void deleteInventory(UUID inventoryId) {

        if (findScopedInventoryById(inventoryId).isEmpty()) {
            throw new ResourceNotFoundException("Inventory not found");
        }

        inventoryRepository.deleteById(inventoryId);
    }

    @Override
    public Page<InventoryResponseDto> getInventories(
            int page,
            int size,
            String sortBy,
            String direction) {

        if (currentUserContextService.isDistributor()) {
            return getScopedInventoryPage(page, size, sortBy, direction);
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return inventoryRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    public Page<InventoryResponseDto> getInventoryByCompany(
            UUID companyId,
            int page,
            int size) {

        if (currentUserContextService.isDistributor()) {
            companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(PageRequest.of(page, size));
            }
        }

        Pageable pageable = PageRequest.of(page, size);
        return inventoryRepository
                .findByDistributorCompany_CompanyId(companyId, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<InventoryResponseDto> getInventoryByChip(
            UUID chipId,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size);

        if (currentUserContextService.isDistributor()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }
            return inventoryRepository
                    .findByDistributorCompany_CompanyIdAndChip_ChipId(
                            companyId,
                            chipId,
                            pageable)
                    .map(this::mapToResponse);
        }

        return inventoryRepository
                .findByChip_ChipId(chipId, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<InventoryResponseDto> getInventoryByStatus(
            String inventoryStatus,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size);

        if (currentUserContextService.isDistributor()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }
            return inventoryRepository
                    .findByDistributorCompany_CompanyIdAndInventoryStatus(
                            companyId,
                            inventoryStatus,
                            pageable)
                    .map(this::mapToResponse);
        }

        return inventoryRepository
                .findByInventoryStatus(inventoryStatus, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public InventoryResponseDto restockInventory(
            UUID inventoryId,
            Integer quantity) {

        Inventory inventory =
                findScopedInventoryById(inventoryId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Inventory not found"));

        int currentQuantity = inventory.getQuantity() != null ? inventory.getQuantity() : 0;
        inventory.setQuantity(currentQuantity + quantity);
        inventory.setInventoryStatus(determineInventoryStatus(inventory.getQuantity()));

        return mapToResponse(inventoryRepository.save(inventory));
    }

    private String determineInventoryStatus(Integer quantity) {
        int currentQuantity = quantity != null ? quantity : 0;

        if (currentQuantity < 50) {
            return "OUT_OF_STOCK";
        }
        if (currentQuantity <= 500) {
            return "LIMITED";
        }
        return "AVAILABLE";
    }

    private Company resolveCompanyForCurrentUser(UUID requestedCompanyId) {
        if (currentUserContextService.isDistributor()) {
            UUID currentCompanyId = currentUserContextService.getCurrentCompanyId();
            if (currentCompanyId == null) {
                throw new ResourceNotFoundException("Company not found");
            }

            return companyRepository.findById(currentCompanyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        }

        return companyRepository.findById(requestedCompanyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
    }

    private Optional<Inventory> findScopedInventoryById(UUID inventoryId) {
        if (currentUserContextService.isDistributor()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Optional.empty();
            }
            return inventoryRepository.findByInventoryIdAndDistributorCompany_CompanyId(
                    inventoryId,
                    companyId);
        }

        return inventoryRepository.findById(inventoryId);
    }

    private Page<InventoryResponseDto> getScopedInventoryPage(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        UUID companyId = currentUserContextService.getCurrentCompanyId();

        if (companyId == null) {
            return Page.empty(pageable);
        }

        return inventoryRepository
                .findByDistributorCompany_CompanyId(companyId, pageable)
                .map(this::mapToResponse);
    }

    private InventoryResponseDto mapToResponse(Inventory inventory) {
        InventoryResponseDto dto = new InventoryResponseDto();
        dto.setInventoryId(inventory.getInventoryId());
        dto.setDistributorCompanyId(inventory.getDistributorCompany().getCompanyId());
        dto.setDistributorCompanyName(inventory.getDistributorCompany().getCompanyName());
        dto.setChipId(inventory.getChip().getChipId());
        dto.setChipName(inventory.getChip().getChipName());
        dto.setWarehouseLocation(inventory.getWarehouseLocation());
        dto.setQuantity(inventory.getQuantity());
        dto.setUnitPrice(inventory.getUnitPrice());
        dto.setInventoryStatus(inventory.getInventoryStatus());
        dto.setImageUrl(inventory.getImageUrl());
        return dto;
    }
}

