package com.semiconductor.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.AnalyticsReport;

public interface AnalyticsReportRepository
        extends JpaRepository<AnalyticsReport, UUID> {

    Optional<AnalyticsReport> findByAnalyticsIdAndCompany_CompanyId(
            UUID analyticsId,
            UUID companyId);

    Optional<AnalyticsReport> findByAnalyticsIdAndCompany_CompanyIdAndIsDeletedFalse(
            UUID analyticsId,
            UUID companyId);

    Optional<AnalyticsReport> findByAnalyticsIdAndIsDeletedFalse(
            UUID analyticsId);

    List<AnalyticsReport> findByCompanyCompanyIdAndIsDeletedFalseOrderByGeneratedAtDesc(UUID companyId);

    org.springframework.data.domain.Page<AnalyticsReport> findByCompanyCompanyIdAndIsDeletedFalse(
            UUID companyId,
            org.springframework.data.domain.Pageable pageable);

    org.springframework.data.domain.Page<AnalyticsReport> findByIsDeletedFalse(
            org.springframework.data.domain.Pageable pageable);

    List<AnalyticsReport> findByIsDeletedFalseOrderByGeneratedAtDesc();
}
