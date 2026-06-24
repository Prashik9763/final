package com.semiconductor.backend.serviceimpl;


import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateFeasibilityAnalysisRequestDto;
import com.semiconductor.backend.dto.request.UpdateFeasibilityAnalysisRequestDto;
import com.semiconductor.backend.dto.response.FeasibilityAnalysisResponseDto;
import com.semiconductor.backend.entity.FeasibilityAnalysis;
import com.semiconductor.backend.entity.Proposal;
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.FeasibilityAnalysisRepository;
import com.semiconductor.backend.repository.ProposalRepository;
import com.semiconductor.backend.repository.RequirementRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.FeasibilityAnalysisService;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional
public class FeasibilityAnalysisServiceImpl
        implements FeasibilityAnalysisService {

    private final FeasibilityAnalysisRepository repository;
    private final ProposalRepository proposalRepository;
    private final RequirementRepository requirementRepository;
    private final UserRepository userRepository;
    private final CurrentUserContextService currentUserContextService;

    public FeasibilityAnalysisServiceImpl(
            FeasibilityAnalysisRepository repository,
            ProposalRepository proposalRepository,
            RequirementRepository requirementRepository,
            UserRepository userRepository,
            CurrentUserContextService currentUserContextService) {

        this.repository = repository;
        this.proposalRepository = proposalRepository;
        this.requirementRepository = requirementRepository;
        this.userRepository = userRepository;
        this.currentUserContextService = currentUserContextService;
    }
    @Override
    public FeasibilityAnalysisResponseDto getByRequirementId(
            UUID requirementId) {

        FeasibilityAnalysis analysis =
                findScopedByRequirementId(requirementId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Feasibility Analysis not found for requirement id: "
                                                + requirementId));
        
        

        return mapToResponse(analysis);
        
        
    }

    @Override
    public FeasibilityAnalysisResponseDto createFeasibilityAnalysis(
            CreateFeasibilityAnalysisRequestDto request) {

    	

        if (currentUserContextService.isDesignHouse()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                throw new ResourceNotFoundException("Analyst not found");
            }
            if (repository.findByRequirementRequirementIdAndAnalyst_Company_CompanyId(
                    request.getRequirementId(),
                    companyId).isPresent()) {
                throw new BadRequestException(
                        "Feasibility Analysis already exists for this requirement");
            }
        } else if (repository.findByRequirementRequirementId(
                request.getRequirementId()).isPresent()) {

            throw new BadRequestException(
                    "Feasibility Analysis already exists for this requirement");
}
        Requirement requirement =
                requirementRepository.findById(
                        request.getRequirementId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Requirement not found"));

        User analyst =
                userRepository.findById(
                        request.getAnalystId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Analyst not found"));

        validateAnalystScope(analyst);

        FeasibilityAnalysis analysis =
                new FeasibilityAnalysis();

        analysis.setRequirement(requirement);
        analysis.setAnalyst(analyst);
        analysis.setFeasibilityStatus(request.getFeasibilityStatus());
        analysis.setEstimatedCost(request.getEstimatedCost());
        analysis.setEstimatedDurationDays(request.getEstimatedDurationDays());
        analysis.setRemarks(request.getRemarks());

        return mapToResponse(
                repository.save(analysis));
    }

    @Override
    public FeasibilityAnalysisResponseDto getFeasibilityAnalysisById(
            UUID feasibilityId) {

        return mapToResponse(
                findScopedById(feasibilityId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Feasibility Analysis not found")));
    }

    @Override
    public List<FeasibilityAnalysisResponseDto>
            getAllFeasibilityAnalyses() {

        return getScopedFeasibilityAnalyses()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public FeasibilityAnalysisResponseDto updateFeasibilityAnalysis(
            UUID feasibilityId,
            UpdateFeasibilityAnalysisRequestDto request) {

        FeasibilityAnalysis analysis =
                findScopedById(feasibilityId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Feasibility Analysis not found"));

        if (request.getFeasibilityStatus() != null)
            analysis.setFeasibilityStatus(request.getFeasibilityStatus());

        if (request.getEstimatedCost() != null)
            analysis.setEstimatedCost(request.getEstimatedCost());

        if (request.getEstimatedDurationDays() != null)
            analysis.setEstimatedDurationDays(request.getEstimatedDurationDays());

        if (request.getRemarks() != null)
            analysis.setRemarks(request.getRemarks());

        return mapToResponse(
                repository.save(analysis));
    }

    @Override
    public void deleteFeasibilityAnalysis(UUID feasibilityId) {

        findScopedById(feasibilityId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Feasibility Analysis not found"));

        proposalRepository.detachFeasibility(feasibilityId);
        repository.deleteById(feasibilityId);
    }

    @Override
    public Page<FeasibilityAnalysisResponseDto> getFeasibilityAnalyses(
            int page,
            int size,
            String sortBy,
            String direction,
            String keyword) {

        Sort sort =
                direction.equalsIgnoreCase("desc")
                        ? Sort.by(sortBy).descending()
                        : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(page, size, sort);

        List<FeasibilityAnalysisResponseDto> filtered =
                getScopedFeasibilityAnalyses()
                        .stream()
                        .filter(analysis -> matchesKeyword(analysis, keyword))
                        .sorted((left, right) -> compareFeasibility(left, right, sortBy, direction))
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        int start = Math.min(page * size, filtered.size());
        int end = Math.min(start + size, filtered.size());
        List<FeasibilityAnalysisResponseDto> pageContent = filtered.subList(start, end);

        return new PageImpl<>(
                pageContent,
                pageable,
                filtered.size());
    }

    private FeasibilityAnalysisResponseDto mapToResponse(
            FeasibilityAnalysis analysis) {

        FeasibilityAnalysisResponseDto dto =
                new FeasibilityAnalysisResponseDto();

        dto.setFeasibilityId(analysis.getFeasibilityId());
        dto.setRequirementId(
                analysis.getRequirement().getRequirementId());
        dto.setRequirementTitle(
                analysis.getRequirement().getTitle());
        if (analysis.getRequirement().getBuyerCompany() != null) {
            dto.setBuyerCompanyId(
                    analysis.getRequirement().getBuyerCompany().getCompanyId());
            dto.setBuyerCompanyName(
                    analysis.getRequirement().getBuyerCompany().getCompanyName());
        }
        dto.setAnalystId(
                analysis.getAnalyst().getUserId());
        dto.setAnalystName(
                analysis.getAnalyst().getFullName());
        dto.setFeasibilityStatus(
                analysis.getFeasibilityStatus());
        dto.setEstimatedCost(
                analysis.getEstimatedCost());
        dto.setEstimatedDurationDays(
                analysis.getEstimatedDurationDays());
        dto.setRemarks(
                analysis.getRemarks());

        return dto;
    }

    private List<FeasibilityAnalysis> getScopedFeasibilityAnalyses() {
        if (currentUserContextService.isDesignHouse() || currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }
            return repository.findByAnalyst_Company_CompanyId(companyId);
        }

        return repository.findAll();
    }

    private boolean matchesKeyword(FeasibilityAnalysis analysis, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String needle = keyword.toLowerCase();
        return contains(analysis.getFeasibilityId(), needle)
                || contains(analysis.getFeasibilityStatus(), needle)
                || contains(analysis.getRemarks(), needle)
                || contains(analysis.getAnalyst() != null ? analysis.getAnalyst().getFullName() : null, needle)
                || contains(analysis.getRequirement() != null ? analysis.getRequirement().getTitle() : null, needle);
    }

    private boolean contains(Object value, String needle) {
        return value != null && value.toString().toLowerCase().contains(needle);
    }

    private int compareFeasibility(
            FeasibilityAnalysis left,
            FeasibilityAnalysis right,
            String sortBy,
            String direction) {

        java.util.Comparator<FeasibilityAnalysis> comparator;
        switch (sortBy) {
            case "feasibilityStatus":
                comparator = java.util.Comparator.comparing(
                        item -> safeString(item.getFeasibilityStatus()),
                        String.CASE_INSENSITIVE_ORDER);
                break;
            case "estimatedCost":
                comparator = java.util.Comparator.comparing(
                        item -> item.getEstimatedCost() == null ? java.math.BigDecimal.ZERO : item.getEstimatedCost());
                break;
            case "estimatedDurationDays":
                comparator = java.util.Comparator.comparingInt(
                        item -> item.getEstimatedDurationDays() == null ? 0 : item.getEstimatedDurationDays());
                break;
            case "remarks":
                comparator = java.util.Comparator.comparing(
                        item -> safeString(item.getRemarks()),
                        String.CASE_INSENSITIVE_ORDER);
                break;
            case "requirementId":
                comparator = java.util.Comparator.comparing(
                        item -> item.getRequirement() == null ? "" : item.getRequirement().getRequirementId().toString(),
                        String.CASE_INSENSITIVE_ORDER);
                break;
            default:
                comparator = java.util.Comparator.comparing(
                        item -> item.getFeasibilityId() == null ? "" : item.getFeasibilityId().toString(),
                        String.CASE_INSENSITIVE_ORDER);
                break;
        }

        if ("desc".equalsIgnoreCase(direction)) {
            comparator = comparator.reversed();
        }
        return comparator.compare(left, right);
    }

    private String safeString(String value) {
        return value == null ? "" : value;
    }

    private java.util.Optional<FeasibilityAnalysis> findScopedById(UUID feasibilityId) {
        if (!currentUserContextService.isDesignHouse() && !currentUserContextService.isManufacturer()) {
            return repository.findById(feasibilityId);
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return java.util.Optional.empty();
        }

        return repository.findByFeasibilityIdAndAnalyst_Company_CompanyId(feasibilityId, companyId);
    }

    private java.util.Optional<FeasibilityAnalysis> findScopedByRequirementId(UUID requirementId) {
        if (!currentUserContextService.isDesignHouse() && !currentUserContextService.isManufacturer()) {
            return repository.findByRequirementRequirementId(requirementId);
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return java.util.Optional.empty();
        }

        return repository.findByRequirementRequirementIdAndAnalyst_Company_CompanyId(requirementId, companyId);
    }

    private void validateAnalystScope(User analyst) {
        if (!currentUserContextService.isDesignHouse() && !currentUserContextService.isManufacturer()) {
            return;
        }

        UUID currentCompanyId = currentUserContextService.getCurrentCompanyId();
        UUID analystCompanyId = analyst.getCompany() == null ? null : analyst.getCompany().getCompanyId();
        if (currentCompanyId == null || analystCompanyId == null || !currentCompanyId.equals(analystCompanyId)) {
            throw new ResourceNotFoundException("Analyst not found");
        }
    }
}
