package com.semiconductor.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.enums.RfqStatus;

public interface RfqRepository
        extends JpaRepository<Rfq, UUID> {

    Optional<Rfq> findByRfqIdAndSupplierCompany_CompanyId(
            UUID rfqId,
            UUID companyId);

    Page<Rfq> findBySupplierCompany_CompanyId(
            UUID companyId,
            Pageable pageable);

    Page<Rfq> findByBuyerCompany_CompanyId(
            UUID companyId,
            Pageable pageable);

    List<Rfq> findBySupplierCompany_CompanyId(
            UUID companyId);

    List<Rfq> findByBuyerCompany_CompanyId(
            UUID companyId);

    List<Rfq> findBySupplierCompany_CompanyIdAndStatus(
            UUID companyId,
            RfqStatus status);

    List<Rfq> findByBuyerCompany_CompanyIdAndStatus(
            UUID companyId,
            RfqStatus status);

    List<Rfq> findBySupplierCompany_CompanyIdAndRfqTypeContainingIgnoreCase(
            UUID companyId,
            String keyword);

    List<Rfq> findByBuyerCompany_CompanyIdAndRfqTypeContainingIgnoreCase(
            UUID companyId,
            String keyword);

    List<Rfq> findBySupplierCompany_CompanyIdAndStatusAndRfqTypeContainingIgnoreCase(
            UUID companyId,
            RfqStatus status,
            String keyword);

    List<Rfq> findByBuyerCompany_CompanyIdAndStatusAndRfqTypeContainingIgnoreCase(
            UUID companyId,
            RfqStatus status,
            String keyword);

	List<Rfq> findByStatus(
	        RfqStatus status);

	List<Rfq> findByRfqTypeContainingIgnoreCase(
	        String keyword);

	List<Rfq> findByStatusAndRfqTypeContainingIgnoreCase(
	        RfqStatus status,
	        String keyword);
}
