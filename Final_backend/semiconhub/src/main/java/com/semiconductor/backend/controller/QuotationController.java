package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateQuotationRequestDto;
import com.semiconductor.backend.dto.request.UpdateQuotationRequestDto;
import com.semiconductor.backend.dto.response.QuotationResponseDto;
import com.semiconductor.backend.service.QuotationService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/quotations")
@SecurityRequirement(name = "bearerAuth")
public class QuotationController {

    private final QuotationService quotationService;

    public QuotationController(
            QuotationService quotationService) {

        this.quotationService = quotationService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<QuotationResponseDto>>
            createQuotation(
                    @Valid
                    @RequestBody
                    CreateQuotationRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Quotation created successfully",
                        quotationService.createQuotation(
                                request)));
    }

    @GetMapping("/{quotationId}")
    public ResponseEntity<ApiResponse<QuotationResponseDto>>
            getQuotationById(
                    @PathVariable UUID quotationId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Quotation fetched successfully",
                        quotationService.getQuotationById(
                                quotationId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<QuotationResponseDto>>>
            getAllQuotations() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Quotations fetched successfully",
                        quotationService.getAllQuotations()));
    }

    @PutMapping("/{quotationId}")
    public ResponseEntity<ApiResponse<QuotationResponseDto>>
            updateQuotation(
                    @PathVariable UUID quotationId,
                    @Valid
                    @RequestBody
                    UpdateQuotationRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Quotation updated successfully",
                        quotationService.updateQuotation(
                                quotationId,
                                request)));
    }

    @DeleteMapping("/{quotationId}")
    public ResponseEntity<ApiResponse<String>>
            deleteQuotation(
                    @PathVariable UUID quotationId) {

        quotationService.deleteQuotation(
                quotationId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Quotation deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<QuotationResponseDto>>>
            getQuotationsPaged(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size,
                    @RequestParam(defaultValue = "quotationId") String sortBy,
                    @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Quotations fetched successfully",
                        quotationService.getQuotations(
                                page,
                                size,
                                sortBy,
                                direction)));
        
    }
    
    @PutMapping("/{quotationId}/submit")
    public ResponseEntity<ApiResponse<QuotationResponseDto>>
            submitQuotation(
                    @PathVariable UUID quotationId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Quotation submitted successfully",
                        quotationService.submitQuotation(
                                quotationId)));
    }

    @PutMapping("/{quotationId}/approve")
    public ResponseEntity<ApiResponse<QuotationResponseDto>>
            approveQuotation(
                    @PathVariable UUID quotationId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Quotation approved successfully",
                        quotationService.approveQuotation(
                                quotationId)));
    }

    @PutMapping("/{quotationId}/reject")
    public ResponseEntity<ApiResponse<QuotationResponseDto>>
            rejectQuotation(
                    @PathVariable UUID quotationId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Quotation rejected successfully",
                        quotationService.rejectQuotation(
                                quotationId)));
    }

    @GetMapping("/rfq/{rfqId}")
    public ResponseEntity<ApiResponse<List<QuotationResponseDto>>>
            getQuotationsByRfq(
                    @PathVariable UUID rfqId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Quotations fetched successfully",
                        quotationService.getQuotationsByRfq(
                                rfqId)));
    }
}


