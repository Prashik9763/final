package com.semiconductor.backend.repository;


import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.Inventory;

public interface InventoryRepository
        extends JpaRepository<Inventory, UUID> {

    Optional<Inventory> findByInventoryIdAndDistributorCompany_CompanyId(
            UUID inventoryId,
            UUID companyId);

    Page<Inventory> findByDistributorCompany_CompanyId(
            UUID companyId,
            Pageable pageable);

    Page<Inventory> findByDistributorCompany_CompanyIdAndInventoryStatus(
            UUID companyId,
            String inventoryStatus,
            Pageable pageable);

    Page<Inventory> findByDistributorCompany_CompanyIdAndChip_ChipId(
            UUID companyId,
            UUID chipId,
            Pageable pageable);

    Page<Inventory> findByChip_ChipId(
            UUID chipId,
            Pageable pageable);
    
    Page<Inventory> findByInventoryStatus(
            String inventoryStatus,
            Pageable pageable);
}

