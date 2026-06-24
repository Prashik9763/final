package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateRfqRequestDto;
import com.semiconductor.backend.dto.request.UpdateRfqRequestDto;
import com.semiconductor.backend.dto.response.RfqResponseDto;
import com.semiconductor.backend.service.RfqService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/rfqs")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "RFQ APIs")
public class RfqController {

    private final RfqService rfqService;

    public RfqController(
            RfqService rfqService) {

        this.rfqService = rfqService;
    }

    @PostMapping
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<RfqResponseDto>>
            createRfq(
                    @Valid
                    @RequestBody
                    CreateRfqRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ created successfully",
                        rfqService.createRfq(request)));
    }

    @GetMapping("/{rfqId}")
    public ResponseEntity<ApiResponse<RfqResponseDto>>
            getRfqById(
                    @PathVariable UUID rfqId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ retrieved successfully",
                        rfqService.getRfqById(rfqId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RfqResponseDto>>>
            getAllRfqs() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQs fetched successfully",
                        rfqService.getAllRfqs()));
    }

    @PutMapping("/{rfqId}")
    @PreAuthorize("hasAnyRole('BUYER','MANUFACTURER')")
    public ResponseEntity<ApiResponse<RfqResponseDto>>
            updateRfq(
                    @PathVariable UUID rfqId,
                    @Valid
                    @RequestBody UpdateRfqRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ updated successfully",
                        rfqService.updateRfq(
                                rfqId,
                                request)));
    }

    @DeleteMapping("/{rfqId}")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<String>>
            deleteRfq(
                    @PathVariable UUID rfqId) {

        rfqService.deleteRfq(rfqId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ deleted successfully",
                        "RFQ deleted successfully"));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<RfqResponseDto>>>
            getRfqsPaged(

                    @RequestParam(defaultValue = "0")
                    int page,

                    @RequestParam(defaultValue = "10")
                    int size,

                    @RequestParam(defaultValue = "rfqId")
                    String sortBy,

                    @RequestParam(defaultValue = "asc")
                    String direction) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQs fetched successfully",
                        rfqService.getRfqs(
                                page,
                                size,
                                sortBy,
                                direction)));
    }
    
    @PutMapping("/{rfqId}/submit")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<RfqResponseDto>>
    submitRfq(
            @PathVariable UUID rfqId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ submitted successfully",
                        rfqService.submitRfq(rfqId)));
    }


    @PutMapping("/{rfqId}/cancel")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<RfqResponseDto>>
    cancelRfq(
            @PathVariable UUID rfqId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ cancelled successfully",
                        rfqService.cancelRfq(rfqId)));
    }


    @GetMapping("/{rfqId}/status")
    public ResponseEntity<ApiResponse<String>>
    getStatus(
            @PathVariable UUID rfqId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ status fetched successfully",
                        rfqService.getRfqStatus(rfqId)));
    }



    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<RfqResponseDto>>>
    getHistory() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ history fetched successfully",
                        rfqService.getRfqHistory()));
    }



    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<RfqResponseDto>>>
    searchRfqs(

            @RequestParam(required = false)
            String keyword,

            @RequestParam(required = false)
            String status) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQs fetched successfully",
                        rfqService.searchRfqs(
                                keyword,
                                status)));
    }



    @GetMapping("/{rfqId}/responses")
    public ResponseEntity<ApiResponse<Object>>
    getResponses(
            @PathVariable UUID rfqId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "RFQ responses fetched successfully",
                        rfqService.getRfqResponses(rfqId)));
    }
}


