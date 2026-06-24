package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateRequirementRequestDto;
import com.semiconductor.backend.dto.request.UpdateRequirementRequestDto;
import com.semiconductor.backend.dto.response.RequirementResponseDto;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.RequirementStatus;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.RequirementRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.RequirementService;

@Service
@Transactional
public class RequirementServiceImpl
        implements RequirementService {

    private final RequirementRepository requirementRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final CurrentUserContextService currentUserContextService;

    public RequirementServiceImpl(
            RequirementRepository requirementRepository,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            CurrentUserContextService currentUserContextService) {

        this.requirementRepository = requirementRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public RequirementResponseDto createRequirement(
            CreateRequirementRequestDto request) {

        Company company =
                companyRepository.findById(
                        request.getBuyerCompanyId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Company not found"));

        User user =
                userRepository.findById(
                        request.getCreatedBy())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"));

        Requirement requirement =
                new Requirement();

        requirement.setBuyerCompany(company);
        requirement.setCreatedBy(user);
        requirement.setTitle(request.getTitle());
        requirement.setRequirementType(request.getRequirementType());
        requirement.setChipCategory(request.getChipCategory());
        requirement.setQuantity(request.getQuantity());
        requirement.setBudget(request.getBudget());
        requirement.setExpectedTimeline(request.getExpectedTimeline());
        requirement.setTechnicalSpecifications(
                request.getTechnicalSpecifications());

        requirement.setStatus(RequirementStatus.SUBMITTED);

        return mapToResponse(
                requirementRepository.save(requirement));
    }

    @Override
    public RequirementResponseDto saveDraftRequirement(
            CreateRequirementRequestDto request) {

        Company company =
                companyRepository.findById(
                        request.getBuyerCompanyId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Company not found"));

        User user =
                userRepository.findById(
                        request.getCreatedBy())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"));

        Requirement requirement =
                new Requirement();

        requirement.setBuyerCompany(company);
        requirement.setCreatedBy(user);
        requirement.setTitle(request.getTitle());
        requirement.setRequirementType(
                request.getRequirementType());
        requirement.setChipCategory(
                request.getChipCategory());
        requirement.setQuantity(
                request.getQuantity());
        requirement.setBudget(
                request.getBudget());
        requirement.setExpectedTimeline(
                request.getExpectedTimeline());
        requirement.setTechnicalSpecifications(
                request.getTechnicalSpecifications());

        requirement.setStatus(
                RequirementStatus.DRAFT);

        return mapToResponse(
                requirementRepository.save(
                        requirement));
    }

    @Override
    public RequirementResponseDto getRequirementById(
            UUID requirementId) {

        return mapToResponse(
                findScopedRequirementById(requirementId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Requirement not found")));
    }

    @Override
    public List<RequirementResponseDto> getAllRequirements() {

        return getScopedRequirements()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public RequirementResponseDto updateRequirement(
            UUID requirementId,
            UpdateRequirementRequestDto request) {

        Requirement requirement =
                findScopedRequirementById(requirementId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Requirement not found"));

        if (request.getTitle() != null)
            requirement.setTitle(request.getTitle());

        if (request.getRequirementType() != null)
            requirement.setRequirementType(
                    request.getRequirementType());

        if (request.getChipCategory() != null)
            requirement.setChipCategory(
                    request.getChipCategory());

        if (request.getQuantity() != null)
            requirement.setQuantity(
                    request.getQuantity());

        if (request.getBudget() != null)
            requirement.setBudget(
                    request.getBudget());

        if (request.getExpectedTimeline() != null)
            requirement.setExpectedTimeline(
                    request.getExpectedTimeline());

        if (request.getTechnicalSpecifications() != null)
            requirement.setTechnicalSpecifications(
                    request.getTechnicalSpecifications());

        if (request.getStatus() != null)
            requirement.setStatus(
                    request.getStatus());

        return mapToResponse(
                requirementRepository.save(requirement));
    }

    @Override
    public void deleteRequirement(UUID requirementId) {

        Requirement requirement =
                findScopedRequirementById(requirementId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Requirement not found"));

        if (requirement.getStatus() == RequirementStatus.CANCELLED) {
            throw new IllegalStateException("Requirement already cancelled");
        }

        // ✅ Soft delete
        requirement.setStatus(RequirementStatus.CANCELLED);

        requirementRepository.save(requirement);
    }

    @Override
    public RequirementResponseDto submitRequirement(
            UUID requirementId) {

        Requirement requirement =
                findScopedRequirementById(
                        requirementId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Requirement not found"));

        if (requirement.getStatus()
                == RequirementStatus.CANCELLED) {

            throw new ResourceNotFoundException(
                    "Cancelled requirement cannot be submitted");
        }

        requirement.setStatus(
                RequirementStatus.SUBMITTED);

        return mapToResponse(
                requirementRepository.save(
                        requirement));
    }

    @Override
    public Page<RequirementResponseDto> getRequirements(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort =
                direction.equalsIgnoreCase("desc")
                        ? Sort.by(sortBy).descending()
                        : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(page, size, sort);

        if (currentUserContextService.isDesignHouse()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }
            return requirementRepository
                    .findByCreatedBy_Company_CompanyId(companyId, pageable)
                    .map(this::mapToResponse);
        }

        return requirementRepository
                .findAll(pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<RequirementResponseDto> searchRequirements(
            String keyword,
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(page, size);

        if (currentUserContextService.isDesignHouse()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }
            return requirementRepository
                    .findByCreatedBy_Company_CompanyIdAndTitleContainingIgnoreCase(
                            companyId,
                            keyword,
                            pageable)
                    .map(this::mapToResponse);
        }

        return requirementRepository
                .findByTitleContainingIgnoreCase(
                        keyword,
                        pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<RequirementResponseDto> getRequirementsByCompany(
            UUID companyId,
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(page, size);

        if (currentUserContextService.isDesignHouse()) {
            companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }
        }

        return requirementRepository
                .findByBuyerCompany_CompanyId(
                        companyId,
                        pageable)
                .map(this::mapToResponse);
    }

    private RequirementResponseDto mapToResponse(
            Requirement requirement) {

        RequirementResponseDto dto =
                new RequirementResponseDto();

        dto.setRequirementId(
                requirement.getRequirementId());

        dto.setBuyerCompanyId(
                requirement.getBuyerCompany().getCompanyId());

        dto.setBuyerCompanyName(
                requirement.getBuyerCompany().getCompanyName());

        dto.setCreatedBy(
                requirement.getCreatedBy().getUserId());

        dto.setCreatedByName(
                requirement.getCreatedBy().getFullName());

        dto.setTitle(requirement.getTitle());
        dto.setRequirementType(requirement.getRequirementType());
        dto.setChipCategory(requirement.getChipCategory());
        dto.setQuantity(requirement.getQuantity());
        dto.setBudget(requirement.getBudget());
        dto.setExpectedTimeline(
                requirement.getExpectedTimeline());
        dto.setTechnicalSpecifications(
                requirement.getTechnicalSpecifications());
        dto.setStatus(requirement.getStatus());

        return dto;
    }

    private List<Requirement> getScopedRequirements() {
        if (currentUserContextService.isDesignHouse()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }
            return requirementRepository.findByCreatedBy_Company_CompanyId(companyId);
        }

        return requirementRepository.findAll();
    }

    private java.util.Optional<Requirement> findScopedRequirementById(UUID requirementId) {
        if (!currentUserContextService.isDesignHouse()) {
            return requirementRepository.findById(requirementId);
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return java.util.Optional.empty();
        }

        return requirementRepository.findByRequirementIdAndCreatedBy_Company_CompanyId(requirementId, companyId);
    }
}
