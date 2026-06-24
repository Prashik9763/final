package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateContractRequestDto;
import com.semiconductor.backend.dto.request.UpdateContractRequestDto;
import com.semiconductor.backend.dto.response.ContractResponseDto;
import com.semiconductor.backend.service.ContractService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/contracts")
@SecurityRequirement(name = "bearerAuth")
public class ContractController {

    private final ContractService contractService;

    public ContractController(
            ContractService contractService) {

        this.contractService = contractService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BUYER', 'DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<ContractResponseDto>>
            createContract(
                    @Valid
                    @RequestBody
                    CreateContractRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Contract created successfully",
                        contractService.createContract(request)));
    }

    @GetMapping("/{contractId}")
    public ResponseEntity<ApiResponse<ContractResponseDto>>
            getContractById(
                    @PathVariable UUID contractId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Contract fetched successfully",
                        contractService.getContractById(contractId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ContractResponseDto>>>
            getAllContracts() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Contracts fetched successfully",
                        contractService.getAllContracts()));
    }

    @PutMapping("/{contractId}")
    @PreAuthorize("hasAnyRole('BUYER', 'DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<ContractResponseDto>>
            updateContract(
                    @PathVariable UUID contractId,
                    @Valid
                    @RequestBody UpdateContractRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Contract updated successfully",
                        contractService.updateContract(
                                contractId,
                                request)));
    }

    @DeleteMapping("/{contractId}")
    @PreAuthorize("hasAnyRole('BUYER', 'DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<String>>
            deleteContract(
                    @PathVariable UUID contractId) {

        contractService.deleteContract(contractId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Contract deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<ContractResponseDto>>>
            getContractsPaged(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size,
                    @RequestParam(defaultValue = "contractId") String sortBy,
                    @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Contracts fetched successfully",
                        contractService.getContracts(
                                page,
                                size,
                                sortBy,
                                direction)));
    }
    @PutMapping("/{contractId}/approve")
    @PreAuthorize("hasAnyRole('BUYER', 'DESIGN_HOUSE', 'MANUFACTURER')")
    public ResponseEntity<ApiResponse<ContractResponseDto>>
            approveContract(
                    @PathVariable UUID contractId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Contract approved successfully",
                        contractService.approveContract(
                                contractId)));
    }

    @PutMapping("/{contractId}/complete")
    @PreAuthorize("hasAnyRole('BUYER', 'DESIGN_HOUSE', 'MANUFACTURER')")
    public ResponseEntity<ApiResponse<ContractResponseDto>>
            completeContract(
                    @PathVariable UUID contractId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Contract completed successfully",
                        contractService.completeContract(
                                contractId)));
    }

    @GetMapping("/rfq/{rfqId}")
    public ResponseEntity<ApiResponse<List<ContractResponseDto>>>
            getContractsByRfq(
                    @PathVariable UUID rfqId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Contracts fetched successfully",
                        contractService.getContractsByRfq(
                                rfqId)));
    }
    
    @PutMapping("/{contractId}/terminate")
    @PreAuthorize("hasAnyRole('BUYER', 'DESIGN_HOUSE', 'MANUFACTURER')")
    public ResponseEntity<ApiResponse<ContractResponseDto>>
            terminateContract(
                    @PathVariable UUID contractId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Contract terminated successfully",
                        contractService.terminateContract(
                                contractId)));
    }
}
