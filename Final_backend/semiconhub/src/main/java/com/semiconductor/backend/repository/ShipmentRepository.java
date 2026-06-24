package com.semiconductor.backend.repository;


import java.util.UUID;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.entity.Shipment;

public interface ShipmentRepository
        extends JpaRepository<Shipment, UUID> {

    Optional<Shipment> findByShipmentIdAndRfq_SupplierCompany_CompanyId(
            UUID shipmentId,
            UUID companyId);

    Optional<Shipment> findByTrackingNumberAndRfq_SupplierCompany_CompanyId(
            String trackingNumber,
            UUID companyId);

    Page<Shipment> findByRfq_SupplierCompany_CompanyId(
            UUID companyId,
            Pageable pageable);

    List<Shipment> findByRfq_SupplierCompany_CompanyId(
            UUID companyId);

    boolean existsByTrackingNumber(
            String trackingNumber);
    Optional<Shipment> findByTrackingNumber(
            String trackingNumber);
}


