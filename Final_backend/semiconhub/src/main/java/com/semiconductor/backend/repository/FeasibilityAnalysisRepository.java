package com.semiconductor.backend.repository;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.FeasibilityAnalysis;

public interface FeasibilityAnalysisRepository
    extends JpaRepository<FeasibilityAnalysis, UUID> {
	Optional<FeasibilityAnalysis> findByRequirementRequirementId(
	 UUID requirementId);

	Optional<FeasibilityAnalysis> findByFeasibilityIdAndAnalyst_Company_CompanyId(
		UUID feasibilityId,
		UUID companyId);

	Optional<FeasibilityAnalysis> findByRequirementRequirementIdAndAnalyst_Company_CompanyId(
		UUID requirementId,
		UUID companyId);

	List<FeasibilityAnalysis> findByAnalyst_Company_CompanyId(
		UUID companyId);

	Page<FeasibilityAnalysis> findByAnalyst_Company_CompanyId(
		UUID companyId,
		Pageable pageable);
}
