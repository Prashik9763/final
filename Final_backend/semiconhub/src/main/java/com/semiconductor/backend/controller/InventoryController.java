package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateInventoryRequestDto;
import com.semiconductor.backend.dto.request.UpdateInventoryRequestDto;
import com.semiconductor.backend.dto.response.InventoryResponseDto;
import com.semiconductor.backend.service.InventoryService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/inventory")
@SecurityRequirement(name = "bearerAuth")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(
            InventoryService inventoryService) {

        this.inventoryService = inventoryService;
    }

    @PostMapping
    @PreAuthorize("hasRole('DISTRIBUTOR')")
    public ResponseEntity<ApiResponse<InventoryResponseDto>>
            createInventory(
                    @Valid
                    @RequestBody
                    CreateInventoryRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Inventory created successfully",
                        inventoryService.createInventory(
                                request)));
    }

    @GetMapping("/{inventoryId}")
    public ResponseEntity<ApiResponse<InventoryResponseDto>>
            getInventoryById(
                    @PathVariable UUID inventoryId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Inventory fetched successfully",
                        inventoryService.getInventoryById(
                                inventoryId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<InventoryResponseDto>>>
            getAllInventories() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Inventories fetched successfully",
                        inventoryService.getAllInventories()));
    }

    @PutMapping("/{inventoryId}")
    @PreAuthorize("hasRole('DISTRIBUTOR')")
    public ResponseEntity<ApiResponse<InventoryResponseDto>>
            updateInventory(
                    @PathVariable UUID inventoryId,
                    @Valid
                    @RequestBody UpdateInventoryRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Inventory updated successfully",
                        inventoryService.updateInventory(
                                inventoryId,
                                request)));
    }

    @DeleteMapping("/{inventoryId}")
    @PreAuthorize("hasRole('DISTRIBUTOR')")
    public ResponseEntity<ApiResponse<String>>
            deleteInventory(
                    @PathVariable UUID inventoryId) {

        inventoryService.deleteInventory(
                inventoryId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Inventory deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<InventoryResponseDto>>>
            getInventoriesPaged(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size,
                    @RequestParam(defaultValue = "inventoryId") String sortBy,
                    @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Inventories fetched successfully",
                        inventoryService.getInventories(
                                page,
                                size,
                                sortBy,
                                direction)));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<ApiResponse<Page<InventoryResponseDto>>>
            getInventoryByCompany(
                    @PathVariable UUID companyId,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Inventory fetched successfully",
                        inventoryService.getInventoryByCompany(
                                companyId,
                                page,
                                size)));
    }

    @GetMapping("/chip/{chipId}")
    public ResponseEntity<ApiResponse<Page<InventoryResponseDto>>>
            getInventoryByChip(
                    @PathVariable UUID chipId,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Inventory fetched successfully",
                        inventoryService.getInventoryByChip(
                                chipId,
                                page,
                                size)));
    }
    
    @GetMapping("/status/{inventoryStatus}")
    public ResponseEntity<ApiResponse<Page<InventoryResponseDto>>>
            getInventoryByStatus(

                    @PathVariable String inventoryStatus,

                    @RequestParam(defaultValue = "0")
                    int page,

                    @RequestParam(defaultValue = "10")
                    int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Inventory fetched successfully",
                        inventoryService.getInventoryByStatus(
                                inventoryStatus,
                                page,
                                size)));
    }

    @PutMapping("/{inventoryId}/restock")
    @PreAuthorize("hasRole('DISTRIBUTOR')")
    public ResponseEntity<ApiResponse<InventoryResponseDto>>
            restockInventory(

                    @PathVariable UUID inventoryId,

                    @RequestParam Integer quantity) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Inventory restocked successfully",
                        inventoryService.restockInventory(
                                inventoryId,
                                quantity)));
    }
    
    
}



