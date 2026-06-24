package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateInventoryRequestDto;
import com.semiconductor.backend.dto.request.UpdateInventoryRequestDto;
import com.semiconductor.backend.dto.response.InventoryResponseDto;

public interface InventoryService {

    InventoryResponseDto createInventory(
            CreateInventoryRequestDto request);

    InventoryResponseDto getInventoryById(
            UUID inventoryId);

    List<InventoryResponseDto> getAllInventories();

    InventoryResponseDto updateInventory(
            UUID inventoryId,
            UpdateInventoryRequestDto request);

    void deleteInventory(
            UUID inventoryId);

    Page<InventoryResponseDto> getInventories(
            int page,
            int size,
            String sortBy,
            String direction);

    Page<InventoryResponseDto> getInventoryByCompany(
            UUID companyId,
            int page,
            int size);

    Page<InventoryResponseDto> getInventoryByChip(
            UUID chipId,
            int page,
            int size);
    
    Page<InventoryResponseDto> getInventoryByStatus(
            String inventoryStatus,
            int page,
            int size);

    InventoryResponseDto restockInventory(
            UUID inventoryId,
            Integer quantity);
}


