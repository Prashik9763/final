package com.semiconductor.backend.repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;

import com.semiconductor.backend.entity.Project;

public interface ProjectRepository
        extends JpaRepository<Project, UUID> {

    Optional<Project> findByProjectIdAndCompany_CompanyId(
            UUID projectId,
            UUID companyId);

    @Query("""
            SELECT DISTINCT p
            FROM Project p
            WHERE p.company.companyId = :companyId
            """)
    List<Project> findDesignHouseProjectsByCompanyId(
            UUID companyId);

    @Query(value = """
            SELECT DISTINCT p
            FROM Project p
            WHERE p.company.companyId = :companyId
            """,
            countQuery = """
            SELECT COUNT(DISTINCT p)
            FROM Project p
            WHERE p.company.companyId = :companyId
            """)
    Page<Project> findDesignHouseProjectsByCompanyId(
            UUID companyId,
            Pageable pageable);

    @Query(value = """
            SELECT DISTINCT p
            FROM Project p
            LEFT JOIN ProjectEngineer pe
                ON pe.project.projectId = p.projectId
            WHERE pe.engineer.userId = :userId
               OR p.proposal.designer.userId = :userId
            """,
            countQuery = """
            SELECT COUNT(DISTINCT p)
            FROM Project p
            LEFT JOIN ProjectEngineer pe
                ON pe.project.projectId = p.projectId
            WHERE pe.engineer.userId = :userId
               OR p.proposal.designer.userId = :userId
            """)
    Page<Project> findDesignHouseProjectsByUserId(
            UUID userId,
            Pageable pageable);

    @Query("""
            SELECT DISTINCT p
            FROM Project p
            LEFT JOIN ProjectEngineer pe
                ON pe.project.projectId = p.projectId
            WHERE pe.engineer.userId = :userId
               OR p.proposal.designer.userId = :userId
            """)
    List<Project> findDesignHouseProjectsByUserId(
            UUID userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Project p
            set p.proposal = null
            where p.proposal.proposalId = :proposalId
            """)
    int detachProposal(@Param("proposalId") UUID proposalId);
}
