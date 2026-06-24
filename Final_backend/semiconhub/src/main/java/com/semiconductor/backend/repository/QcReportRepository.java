package com.semiconductor.backend.repository;


import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.QcReport;

public interface QcReportRepository
        extends JpaRepository<QcReport, UUID> {

    Page<QcReport> findByBatch_BatchId(
            UUID batchId,
            Pageable pageable);

    Page<QcReport> findByBatch_ManufacturerCompany_CompanyId(
            UUID companyId,
            Pageable pageable);

    java.util.Optional<QcReport> findByQcReportIdAndBatch_ManufacturerCompany_CompanyId(
            UUID qcReportId,
            UUID companyId);
}
