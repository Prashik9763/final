package com.semiconductor.backend.repository;


import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.ProductionBatch;

public interface ProductionBatchRepository
        extends JpaRepository<ProductionBatch, UUID> {

    boolean existsByBatchCode(
            String batchCode);

    Page<ProductionBatch> findByChip_ChipId(
            UUID chipId,
            Pageable pageable);

    Page<ProductionBatch> findByChip_ChipIdAndManufacturerCompany_CompanyId(
            UUID chipId,
            UUID companyId,
            Pageable pageable);

    java.util.Optional<ProductionBatch> findByBatchIdAndManufacturerCompany_CompanyId(
            UUID batchId,
            UUID companyId);
    
    Page<ProductionBatch> findByManufacturerCompany_CompanyId(
            UUID companyId,
            Pageable pageable);
}

