package com.semiconductor.backend.repository;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.enums.ChipType;
import com.semiconductor.backend.enums.Status;

public interface ChipRepository
        extends JpaRepository<Chip, UUID> {

    boolean existsByChipName(
            String chipName);

    Page<Chip> findByChipNameContainingIgnoreCase(
            String keyword,
            Pageable pageable);

    Page<Chip> findByManufacturerCompany_CompanyId(
            UUID companyId,
            Pageable pageable);

    Page<Chip> findByManufacturerCompany_CompanyIdAndStatus(
            UUID companyId,
            Status status,
            Pageable pageable);

    Page<Chip> findByManufacturerCompany_CompanyIdAndStatusAndChipNameContainingIgnoreCase(
            UUID companyId,
            Status status,
            String keyword,
            Pageable pageable);

    java.util.Optional<Chip> findByChipIdAndManufacturerCompany_CompanyId(
            UUID chipId,
            UUID companyId);

    List<Chip> findByManufacturerCompany_CompanyIdAndStatus(
            UUID companyId,
            Status status);
    
    Page<Chip> findByChipType(
            ChipType chipType,
            Pageable pageable);

    List<Chip> findByStatus(
            Status status);

    @org.springframework.data.jpa.repository.Query("SELECT c FROM Chip c WHERE c.status = com.semiconductor.backend.enums.Status.ACTIVE AND " +
           "(:keyword IS NULL OR LOWER(c.chipName) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:chipType IS NULL OR c.chipType = :chipType)")
    Page<Chip> findMarketplaceChips(String keyword, ChipType chipType, Pageable pageable);
}


