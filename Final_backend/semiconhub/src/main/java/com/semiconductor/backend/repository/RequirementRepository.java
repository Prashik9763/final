package com.semiconductor.backend.repository;


import java.util.UUID;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.Requirement;

public interface RequirementRepository
        extends JpaRepository<Requirement, UUID> {

    Page<Requirement> findByTitleContainingIgnoreCase(
            String keyword,
            Pageable pageable);

    Page<Requirement> findByBuyerCompany_CompanyId(
            UUID companyId,
            Pageable pageable);

    List<Requirement> findByCreatedBy_Company_CompanyId(
            UUID companyId);

    Page<Requirement> findByCreatedBy_Company_CompanyId(
            UUID companyId,
            Pageable pageable);

    Page<Requirement> findByCreatedBy_Company_CompanyIdAndTitleContainingIgnoreCase(
            UUID companyId,
            String keyword,
            Pageable pageable);

    java.util.Optional<Requirement> findByRequirementIdAndCreatedBy_Company_CompanyId(
            UUID requirementId,
            UUID companyId);
}

