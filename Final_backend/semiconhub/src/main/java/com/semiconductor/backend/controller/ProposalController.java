package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateProposalRequestDto;
import com.semiconductor.backend.dto.request.UpdateProposalRequestDto;
import com.semiconductor.backend.dto.response.ProposalResponseDto;
import com.semiconductor.backend.service.ProposalService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/proposals")
@SecurityRequirement(name = "bearerAuth")
public class ProposalController {

    private final ProposalService proposalService;

    public ProposalController(
            ProposalService proposalService) {
        this.proposalService = proposalService;
    }

    @PostMapping
    @PreAuthorize("hasRole('DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<ProposalResponseDto>>
            create(@Valid @RequestBody CreateProposalRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Proposal created successfully",
                        proposalService.createProposal(request)));
    }

    @GetMapping("/{proposalId}")
    public ResponseEntity<ApiResponse<ProposalResponseDto>>
            getById(@PathVariable UUID proposalId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Proposal fetched successfully",
                        proposalService.getProposalById(proposalId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProposalResponseDto>>>
            getAll() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Proposals fetched successfully",
                        proposalService.getAllProposals()));
    }

    @PutMapping("/{proposalId}")
    @PreAuthorize("hasRole('DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<ProposalResponseDto>>
            update(
                    @PathVariable UUID proposalId,
                    @Valid
                    @RequestBody UpdateProposalRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Proposal updated successfully",
                        proposalService.updateProposal(
                                proposalId,
                                request)));
    }

    @DeleteMapping("/{proposalId}")
    @PreAuthorize("hasRole('DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<String>>
            delete(@PathVariable UUID proposalId) {

        proposalService.deleteProposal(proposalId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Proposal deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<ProposalResponseDto>>>
            paged(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size,
                    @RequestParam(defaultValue = "proposalId") String sortBy,
                    @RequestParam(defaultValue = "asc") String direction,
                    @RequestParam(defaultValue = "") String keyword) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Proposals fetched successfully",
                        proposalService.getProposals(
                                page,
                                size,
                                sortBy,
                                direction,
                                keyword)));
    }
}

