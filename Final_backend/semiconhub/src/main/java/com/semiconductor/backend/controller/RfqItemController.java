package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateRfqItemRequestDto;
import com.semiconductor.backend.dto.request.UpdateRfqItemRequestDto;
import com.semiconductor.backend.dto.response.RfqItemResponseDto;
import com.semiconductor.backend.service.RfqItemService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/rfq-items")
@SecurityRequirement(name = "bearerAuth")
public class RfqItemController {

    private final RfqItemService rfqItemService;

    public RfqItemController(
            RfqItemService rfqItemService) {

        this.rfqItemService = rfqItemService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RfqItemResponseDto>>
            createRfqItem(
                    @Valid
                    @RequestBody
                    CreateRfqItemRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ Item created successfully",
                        rfqItemService.createRfqItem(request)));
    }

    @GetMapping("/{rfqItemId}")
    public ResponseEntity<ApiResponse<RfqItemResponseDto>>
            getRfqItemById(
                    @PathVariable UUID rfqItemId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ Item retrieved successfully",
                        rfqItemService.getRfqItemById(
                                rfqItemId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RfqItemResponseDto>>>
            getAllRfqItems() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ Items retrieved successfully",
                        rfqItemService.getAllRfqItems()));
    }

    @PutMapping("/{rfqItemId}")
    public ResponseEntity<ApiResponse<RfqItemResponseDto>>
            updateRfqItem(
                    @PathVariable UUID rfqItemId,
                    @Valid
                    @RequestBody
                    UpdateRfqItemRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ Item updated successfully",
                        rfqItemService.updateRfqItem(
                                rfqItemId,
                                request)));
    }

    @DeleteMapping("/{rfqItemId}")
    public ResponseEntity<ApiResponse<String>>
            deleteRfqItem(
                    @PathVariable UUID rfqItemId) {

        rfqItemService.deleteRfqItem(
                rfqItemId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ Item deleted successfully",
                        "RFQ Item deleted successfully"));
    }

    @GetMapping("/rfq/{rfqId}")
    public ResponseEntity<ApiResponse<List<RfqItemResponseDto>>>
            getRfqItemsByRfqId(@PathVariable UUID rfqId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ Items retrieved successfully",
                        rfqItemService.getRfqItemsByRfqId(rfqId)));
    }
}

