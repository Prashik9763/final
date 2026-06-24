package com.semiconductor.backend.repository;


import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.ProjectMilestone;

public interface ProjectMilestoneRepository
        extends JpaRepository<ProjectMilestone, UUID> {

    Page<ProjectMilestone> findByProject_Company_CompanyId(
            UUID companyId,
            Pageable pageable);

    java.util.List<ProjectMilestone> findByProject_Company_CompanyId(
            UUID companyId);

    java.util.Optional<ProjectMilestone> findByMilestoneIdAndProject_Company_CompanyId(
            UUID milestoneId,
            UUID companyId);
}

