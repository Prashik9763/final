package com.semiconductor.backend.repository;


import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.ProductionEvent;

public interface ProductionEventRepository
        extends JpaRepository<ProductionEvent, UUID> {

    Page<ProductionEvent> findByBatch_BatchId(
            UUID batchId,
            Pageable pageable);

    Page<ProductionEvent> findByBatch_ManufacturerCompany_CompanyId(
            UUID companyId,
            Pageable pageable);

    Page<ProductionEvent> findByBatch_BatchIdAndBatch_ManufacturerCompany_CompanyId(
            UUID batchId,
            UUID companyId,
            Pageable pageable);

    java.util.Optional<ProductionEvent> findByEventIdAndBatch_ManufacturerCompany_CompanyId(
            UUID eventId,
            UUID companyId);
}

