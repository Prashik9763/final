package com.semiconductor.backend.repository;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.semiconductor.backend.entity.RegistrationDraft;
import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.enums.RegistrationDraftStatus;

public interface RegistrationDraftRepository extends JpaRepository<RegistrationDraft, UUID> {

    boolean existsByFinalUserId(UUID finalUserId);

    @Query("""
            SELECT COUNT(DISTINCT rd.finalCompanyId)
            FROM RegistrationDraft rd
            WHERE rd.companyType = :companyType
              AND rd.status = com.semiconductor.backend.enums.RegistrationDraftStatus.APPROVED
              AND rd.finalCompanyId IS NOT NULL
            """)
    long countApprovedCompaniesByType(CompanyType companyType);

    @Query("""
            SELECT rd
            FROM RegistrationDraft rd
            WHERE (:status IS NULL OR rd.status = :status)
              AND rd.submittedAt IS NOT NULL
              AND (
                    :keyword IS NULL
                    OR TRIM(:keyword) = ''
                    OR LOWER(COALESCE(rd.companyName, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(COALESCE(rd.companyEmail, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(COALESCE(rd.adminFullName, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  )
            """)
    Page<RegistrationDraft> findForApprovalQueue(
            RegistrationDraftStatus status,
            String keyword,
            Pageable pageable);
}
