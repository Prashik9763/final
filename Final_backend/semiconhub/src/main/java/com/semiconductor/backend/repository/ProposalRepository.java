package com.semiconductor.backend.repository;


import java.util.Optional;
import java.util.UUID;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.semiconductor.backend.entity.Proposal;

public interface ProposalRepository
        extends JpaRepository<Proposal, UUID> {
	
    Optional<Proposal> findByFeasibilityAnalysis_FeasibilityId(
	        UUID feasibilityId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Proposal p
            set p.feasibilityAnalysis = null
            where p.feasibilityAnalysis.feasibilityId = :feasibilityId
            """)
    int detachFeasibility(@Param("feasibilityId") UUID feasibilityId);

    List<Proposal> findByFeasibilityAnalysis_FeasibilityIdAndDesigner_Company_CompanyId(
            UUID feasibilityId,
            UUID companyId);

    Optional<Proposal> findByProposalIdAndDesigner_Company_CompanyId(
            UUID proposalId,
            UUID companyId);

    Optional<Proposal> findByProposalIdAndDesigner_UserId(
            UUID proposalId,
            UUID userId);

    List<Proposal> findByDesigner_Company_CompanyId(
            UUID companyId);

    List<Proposal> findByDesigner_UserId(
            UUID userId);

    Page<Proposal> findByDesigner_Company_CompanyId(
            UUID companyId,
            Pageable pageable);

    Page<Proposal> findByDesigner_UserId(
            UUID userId,
            Pageable pageable);
}

