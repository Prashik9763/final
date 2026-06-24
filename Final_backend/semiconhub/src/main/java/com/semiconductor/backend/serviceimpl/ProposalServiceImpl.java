package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateProposalRequestDto;
import com.semiconductor.backend.dto.request.UpdateProposalRequestDto;
import com.semiconductor.backend.dto.response.ProposalResponseDto;
import com.semiconductor.backend.entity.FeasibilityAnalysis;
import com.semiconductor.backend.entity.Proposal;
import com.semiconductor.backend.entity.Project;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.FeasibilityAnalysisRepository;
import com.semiconductor.backend.repository.ProposalRepository;
import com.semiconductor.backend.repository.ProjectRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.ProposalService;

@Service
@Transactional
public class ProposalServiceImpl
        implements ProposalService {

    private final ProposalRepository proposalRepository;
    private final FeasibilityAnalysisRepository feasibilityRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final CurrentUserContextService currentUserContextService;

    public ProposalServiceImpl(
            ProposalRepository proposalRepository,
            FeasibilityAnalysisRepository feasibilityRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            CurrentUserContextService currentUserContextService) {

        this.proposalRepository = proposalRepository;
        this.feasibilityRepository = feasibilityRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public ProposalResponseDto createProposal(
            CreateProposalRequestDto request) {

        FeasibilityAnalysis feasibility =
                findScopedFeasibilityById(
                        request.getFeasibilityId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Feasibility analysis not found"));

        User designer =
                userRepository.findById(
                        request.getDesignerId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Designer not found"));

        validateDesignerScope(designer);

        Proposal proposal = new Proposal();

        proposal.setFeasibilityAnalysis(feasibility);
        proposal.setDesigner(designer);
        proposal.setProposalTitle(request.getProposalTitle());
        proposal.setProposalDescription(request.getProposalDescription());
        proposal.setEstimatedBudget(request.getEstimatedBudget());
        proposal.setProposalStatus(request.getProposalStatus());

        return mapToResponse(
                proposalRepository.save(proposal));
    }

    @Override
    public ProposalResponseDto approveProposal(
            UUID proposalId) {

        Proposal proposal =
                findScopedProposalById(proposalId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Proposal not found"));

        proposal.setProposalStatus("APPROVED");

        return mapToResponse(
                proposalRepository.save(proposal));
    }

    @Override
    public ProposalResponseDto rejectProposal(
            UUID proposalId) {

        Proposal proposal =
                findScopedProposalById(proposalId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Proposal not found"));

        proposal.setProposalStatus("REJECTED");

        return mapToResponse(
                proposalRepository.save(proposal));
    }

    @Override
    public ProposalResponseDto getProposalById(UUID proposalId) {

        return mapToResponse(
                findScopedProposalById(proposalId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Proposal not found")));
    }

    @Override
    public List<ProposalResponseDto> getAllProposals() {

        return getScopedProposals()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProposalResponseDto updateProposal(
            UUID proposalId,
            UpdateProposalRequestDto request) {

        Proposal proposal =
                findScopedProposalById(proposalId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Proposal not found"));

        if (request.getProposalTitle() != null)
            proposal.setProposalTitle(request.getProposalTitle());

        if (request.getProposalDescription() != null)
            proposal.setProposalDescription(request.getProposalDescription());

        if (request.getEstimatedBudget() != null)
            proposal.setEstimatedBudget(request.getEstimatedBudget());

        if (request.getProposalStatus() != null)
            proposal.setProposalStatus(request.getProposalStatus());

        return mapToResponse(
                proposalRepository.save(proposal));
    }

    @Override
    public void deleteProposal(UUID proposalId) {

        if (findScopedProposalById(proposalId).isEmpty()) {
            throw new ResourceNotFoundException("Proposal not found");
        }

        projectRepository.detachProposal(proposalId);
        proposalRepository.deleteById(proposalId);
    }

    @Override
    public Page<ProposalResponseDto> getProposals(
            int page,
            int size,
            String sortBy,
            String direction,
            String keyword) {

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        direction.equalsIgnoreCase("desc")
                                ? Sort.by(sortBy).descending()
                                : Sort.by(sortBy).ascending());

        if (!currentUserContextService.isDesignHouse()) {
            return Page.empty(pageable);
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return Page.empty(pageable);
        }

        List<ProposalResponseDto> filtered =
                getScopedProposals()
                        .stream()
                        .filter(proposal -> matchesKeyword(proposal, keyword))
                        .sorted((left, right) -> compareProposals(left, right, sortBy, direction))
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        int start = Math.min(page * size, filtered.size());
        int end = Math.min(start + size, filtered.size());

        return new PageImpl<>(
                filtered.subList(start, end),
                pageable,
                filtered.size());
    }

    private ProposalResponseDto mapToResponse(
            Proposal proposal) {

        ProposalResponseDto dto =
                new ProposalResponseDto();

        dto.setProposalId(proposal.getProposalId());
        if (proposal.getFeasibilityAnalysis() != null) {
            dto.setFeasibilityId(
                    proposal.getFeasibilityAnalysis().getFeasibilityId());
        }
        if (proposal.getDesigner() != null) {
            dto.setDesignerId(
                    proposal.getDesigner().getUserId());
            dto.setDesignerName(
                    proposal.getDesigner().getFullName());
        }
        dto.setProposalTitle(proposal.getProposalTitle());
        dto.setProposalDescription(proposal.getProposalDescription());
        dto.setEstimatedBudget(proposal.getEstimatedBudget());
        dto.setProposalStatus(proposal.getProposalStatus());

        return dto;
    }

    private List<Proposal> getScopedProposals() {
        if (!currentUserContextService.isDesignHouse()) {
            return List.of();
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return List.of();
        }

        return proposalRepository.findByDesigner_Company_CompanyId(companyId);
    }

    private java.util.Optional<Proposal> findScopedProposalById(UUID proposalId) {
        if (!currentUserContextService.isDesignHouse()) {
            return java.util.Optional.empty();
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return java.util.Optional.empty();
        }

        return proposalRepository.findByProposalIdAndDesigner_Company_CompanyId(proposalId, companyId);
    }

    private java.util.Optional<FeasibilityAnalysis> findScopedFeasibilityById(UUID feasibilityId) {
        if (!currentUserContextService.isDesignHouse()) {
            return java.util.Optional.empty();
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return java.util.Optional.empty();
        }

        return feasibilityRepository.findByFeasibilityIdAndAnalyst_Company_CompanyId(feasibilityId, companyId);
    }

    private void validateDesignerScope(User designer) {
        if (!currentUserContextService.isDesignHouse()) {
            return;
        }

        UUID currentCompanyId = currentUserContextService.getCurrentCompanyId();
        UUID designerCompanyId = designer.getCompany() == null ? null : designer.getCompany().getCompanyId();
        if (currentCompanyId == null || designerCompanyId == null || !currentCompanyId.equals(designerCompanyId)) {
            throw new ResourceNotFoundException("Designer not found");
        }
    }

    private boolean matchesKeyword(Proposal proposal, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }

        String needle = keyword.toLowerCase();
        return contains(proposal.getProposalId(), needle)
                || contains(proposal.getProposalTitle(), needle)
                || contains(proposal.getProposalDescription(), needle)
                || contains(proposal.getProposalStatus(), needle)
                || contains(proposal.getEstimatedBudget(), needle)
                || contains(proposal.getDesigner() != null ? proposal.getDesigner().getFullName() : null, needle)
                || contains(proposal.getFeasibilityAnalysis() != null ? proposal.getFeasibilityAnalysis().getRemarks() : null, needle);
    }

    private boolean contains(Object value, String needle) {
        return value != null && value.toString().toLowerCase().contains(needle);
    }

    private int compareProposals(Proposal left, Proposal right, String sortBy, String direction) {
        java.util.Comparator<Proposal> comparator;
        switch (sortBy) {
            case "proposalTitle":
                comparator = java.util.Comparator.comparing(
                        item -> safeString(item.getProposalTitle()),
                        String.CASE_INSENSITIVE_ORDER);
                break;
            case "proposalDescription":
                comparator = java.util.Comparator.comparing(
                        item -> safeString(item.getProposalDescription()),
                        String.CASE_INSENSITIVE_ORDER);
                break;
            case "proposalStatus":
                comparator = java.util.Comparator.comparing(
                        item -> safeString(item.getProposalStatus()),
                        String.CASE_INSENSITIVE_ORDER);
                break;
            case "estimatedBudget":
                comparator = java.util.Comparator.comparing(
                        item -> item.getEstimatedBudget() == null ? java.math.BigDecimal.ZERO : item.getEstimatedBudget());
                break;
            default:
                comparator = java.util.Comparator.comparing(
                        item -> item.getProposalId() == null ? "" : item.getProposalId().toString(),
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
}
