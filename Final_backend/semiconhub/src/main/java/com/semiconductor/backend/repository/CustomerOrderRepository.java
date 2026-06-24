package com.semiconductor.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.CustomerOrder;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, UUID> {

    Optional<CustomerOrder> findByOrderIdAndBuyerCompany_CompanyId(UUID orderId, UUID companyId);

    Optional<CustomerOrder> findByOrderIdAndDistributorCompany_CompanyId(UUID orderId, UUID companyId);

    Optional<CustomerOrder> findByOrderNumber(String orderNumber);

    boolean existsByOrderNumber(String orderNumber);

    Page<CustomerOrder> findByBuyerCompany_CompanyId(UUID companyId, Pageable pageable);

    Page<CustomerOrder> findByDistributorCompany_CompanyId(UUID companyId, Pageable pageable);

    List<CustomerOrder> findByBuyerCompany_CompanyIdOrderByOrderDateDesc(UUID companyId);
}
