package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateContractRequestDto;
import com.semiconductor.backend.dto.request.UpdateContractRequestDto;
import com.semiconductor.backend.dto.response.ContractResponseDto;

public interface ContractService {

    ContractResponseDto createContract(
            CreateContractRequestDto request);

    ContractResponseDto getContractById(
            UUID contractId);

    List<ContractResponseDto> getAllContracts();

    ContractResponseDto updateContract(
            UUID contractId,
            UpdateContractRequestDto request);

    void deleteContract(
            UUID contractId);

    Page<ContractResponseDto> getContracts(
            int page,
            int size,
            String sortBy,
            String direction);
    
    ContractResponseDto approveContract(
            UUID contractId);

    ContractResponseDto completeContract(
            UUID contractId);
    
    ContractResponseDto terminateContract(
            UUID contractId);


    List<ContractResponseDto> getContractsByRfq(
            UUID rfqId);
}

