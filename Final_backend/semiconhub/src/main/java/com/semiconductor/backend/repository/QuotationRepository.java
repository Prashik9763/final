package com.semiconductor.backend.repository;


import java.util.*;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.entity.Quotation;

public interface QuotationRepository
        extends JpaRepository<Quotation, UUID> {
	List<Quotation> findByRfq_RfqId(UUID rfqId);

    Optional<Quotation> findByQuotationIdAndRfq_BuyerCompany_CompanyId(UUID quotationId, UUID companyId);

    Page<Quotation> findByRfq_BuyerCompany_CompanyId(UUID companyId, Pageable pageable);

    List<Quotation> findByRfq_BuyerCompany_CompanyId(UUID companyId);
}


