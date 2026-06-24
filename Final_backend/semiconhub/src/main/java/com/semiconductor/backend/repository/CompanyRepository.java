package com.semiconductor.backend.repository;


import java.util.Optional;
import java.util.UUID;

import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.enums.CompanyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository
        extends JpaRepository<Company, UUID> {

    Optional<Company> findByEmail(
            String email);

    boolean existsByEmail(
            String email);

    boolean existsByGstNumber(
            String gstNumber);

    boolean existsByContactNumber(
            String contactNumber);
    
    Page<Company> findByCompanyNameContainingIgnoreCase(
            String companyName,
            Pageable pageable);
    
    Page<Company> findByCompanyType(
            CompanyType companyType,
            Pageable pageable);

    long countByCompanyType(
            CompanyType companyType);

    long countByCompanyTypeAndStatus(
            CompanyType companyType,
            CompanyStatus status);

    Page<Company> findByStatus(
            CompanyStatus status,
            Pageable pageable);
}
