package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateProposalRequestDto;
import com.semiconductor.backend.dto.request.UpdateProposalRequestDto;
import com.semiconductor.backend.dto.response.ProposalResponseDto;

public interface ProposalService {

    ProposalResponseDto createProposal(
            CreateProposalRequestDto request);

    ProposalResponseDto getProposalById(
            UUID proposalId);

    List<ProposalResponseDto> getAllProposals();
    ProposalResponseDto approveProposal(
            UUID proposalId);

    ProposalResponseDto rejectProposal(
            UUID proposalId);
    

    ProposalResponseDto updateProposal(
            UUID proposalId,
            UpdateProposalRequestDto request);

    void deleteProposal(
            UUID proposalId);

    Page<ProposalResponseDto> getProposals(
            int page,
            int size,
            String sortBy,
            String direction,
            String keyword);
}

