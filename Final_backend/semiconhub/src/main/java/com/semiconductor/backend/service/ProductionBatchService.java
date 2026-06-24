package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateProductionBatchRequestDto;
import com.semiconductor.backend.dto.request.UpdateProductionBatchRequestDto;
import com.semiconductor.backend.dto.response.ProductionBatchResponseDto;

public interface ProductionBatchService {

    ProductionBatchResponseDto createBatch(
            CreateProductionBatchRequestDto request);

    ProductionBatchResponseDto getBatchById(
            UUID batchId);

    List<ProductionBatchResponseDto> getAllBatches();

    ProductionBatchResponseDto updateBatch(
            UUID batchId,
            UpdateProductionBatchRequestDto request);

    void deleteBatch(
            UUID batchId);

    Page<ProductionBatchResponseDto> getBatches(
            int page,
            int size,
            String sortBy,
            String direction);

    Page<ProductionBatchResponseDto> getBatchesByChip(
            UUID chipId,
            int page,
            int size);
    
    ProductionBatchResponseDto startBatch(
            UUID batchId);

    ProductionBatchResponseDto completeBatch(
            UUID batchId);

    Page<ProductionBatchResponseDto> getBatchesByCompany(
            UUID companyId,
            int page,
            int size);
}

