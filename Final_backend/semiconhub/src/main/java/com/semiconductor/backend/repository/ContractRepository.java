package com.semiconductor.backend.repository;

import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.entity.Contract;

public interface ContractRepository
        extends JpaRepository<Contract, UUID> {
	List<Contract> findByRfq_RfqId(
	        UUID rfqId);

    Optional<Contract> findByContractIdAndBuyerCompany_CompanyId(UUID contractId, UUID companyId);

    Optional<Contract> findByContractIdAndSupplierCompany_CompanyId(UUID contractId, UUID companyId);

    Page<Contract> findByBuyerCompany_CompanyId(UUID companyId, Pageable pageable);

    List<Contract> findByBuyerCompany_CompanyId(UUID companyId);

    Page<Contract> findBySupplierCompany_CompanyId(UUID companyId, Pageable pageable);

    List<Contract> findBySupplierCompany_CompanyId(UUID companyId);
}
