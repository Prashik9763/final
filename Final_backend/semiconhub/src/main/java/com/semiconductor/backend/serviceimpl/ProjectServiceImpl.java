package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateProjectRequestDto;
import com.semiconductor.backend.dto.request.UpdateProjectRequestDto;
import com.semiconductor.backend.dto.response.ProjectResponseDto;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.FeasibilityAnalysis;
import com.semiconductor.backend.entity.Project;
import com.semiconductor.backend.entity.ProjectEngineer;
import com.semiconductor.backend.entity.Proposal;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.FeasibilityAnalysisRepository;
import com.semiconductor.backend.repository.ProjectEngineerRepository;
import com.semiconductor.backend.repository.ProjectRepository;
import com.semiconductor.backend.repository.ProposalRepository;
import com.semiconductor.backend.service.ProjectService;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final ProposalRepository proposalRepository;
    private final FeasibilityAnalysisRepository feasibilityAnalysisRepository;
    private final ProjectEngineerRepository projectEngineerRepository;
    private final CompanyRepository companyRepository;
    private final CurrentUserContextService currentUserContextService;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            ProposalRepository proposalRepository,
            FeasibilityAnalysisRepository feasibilityAnalysisRepository,
            ProjectEngineerRepository projectEngineerRepository,
            CompanyRepository companyRepository,
            CurrentUserContextService currentUserContextService) {

        this.projectRepository = projectRepository;
        this.proposalRepository = proposalRepository;
        this.feasibilityAnalysisRepository = feasibilityAnalysisRepository;
        this.projectEngineerRepository = projectEngineerRepository;
        this.companyRepository = companyRepository;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public ProjectResponseDto updateProjectStatus(UUID projectId, String projectStatus) {
        Project project = findScopedProjectById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        project.setProjectStatus(projectStatus);
        return mapToResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDto completeProject(UUID projectId) {
        Project project = findScopedProjectById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        project.setProjectStatus("COMPLETED");
        return mapToResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDto createProject(CreateProjectRequestDto request) {
        Proposal proposal = resolveProposalForCreate(request);

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            throw new ResourceNotFoundException("Company not found");
        }

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        Project project = new Project();
        project.setProposal(proposal);
        project.setCompany(company);
        project.setProjectName(request.getProjectName());
        project.setProjectDescription(request.getProjectDescription());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setProjectStatus(request.getProjectStatus());

        return mapToResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDto getProjectById(UUID projectId) {
        return mapToResponse(findScopedProjectById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found")));
    }

    @Override
    public List<ProjectResponseDto> getAllProjects() {
        return getScopedProjects().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public ProjectResponseDto updateProject(UUID projectId, UpdateProjectRequestDto request) {
        Project project = findScopedProjectById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        if (request.getProjectName() != null)
            project.setProjectName(request.getProjectName());

        if (request.getProjectDescription() != null)
            project.setProjectDescription(request.getProjectDescription());

        if (request.getStartDate() != null)
            project.setStartDate(request.getStartDate());

        if (request.getEndDate() != null)
            project.setEndDate(request.getEndDate());

        if (request.getProjectStatus() != null)
            project.setProjectStatus(request.getProjectStatus());

        return mapToResponse(projectRepository.save(project));
    }

    @Override
    public void deleteProject(UUID projectId) {
        if (findScopedProjectById(projectId).isEmpty()) {
            throw new ResourceNotFoundException("Project not found");
        }
        projectRepository.deleteById(projectId);
    }

    @Override
    public Page<ProjectResponseDto> getProjects(int page, int size, String sortBy, String direction, String keyword) {
        Pageable pageable = PageRequest.of(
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

        List<Project> scopedProjects = getScopedProjects();
        List<ProjectResponseDto> filtered = scopedProjects.stream()
                .filter(project -> matchesKeyword(project, keyword))
                .sorted((left, right) -> compareProjects(left, right, sortBy, direction))
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        int start = Math.min(page * size, filtered.size());
        int end = Math.min(start + size, filtered.size());

        return new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
    }

    private Proposal resolveProposalForCreate(CreateProjectRequestDto request) {
        if (request.getProposalId() != null) {
            return findScopedProposalById(request.getProposalId())
                    .orElseThrow(() -> new ResourceNotFoundException("Proposal not found"));
        }

        if (request.getRequirementId() == null) {
            throw new BadRequestException("Proposal or requirement is required to create a project");
        }

        FeasibilityAnalysis feasibility = findScopedFeasibilityByRequirementId(request.getRequirementId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Feasibility analysis not found for requirement id: " + request.getRequirementId()));

        return proposalRepository.findByFeasibilityAnalysis_FeasibilityId(feasibility.getFeasibilityId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Proposal not found for requirement id: " + request.getRequirementId()));
    }

    private ProjectResponseDto mapToResponse(Project project) {
        ProjectResponseDto dto = new ProjectResponseDto();
        dto.setProjectId(project.getProjectId());

        if (project.getProposal() != null) {
            dto.setProposalId(project.getProposal().getProposalId());
            dto.setProposalTitle(project.getProposal().getProposalTitle());
        }

        dto.setProjectName(project.getProjectName());
        dto.setProjectDescription(project.getProjectDescription());

        resolveCoordinator(project).ifPresent(coordinator -> {
            dto.setCoordinatorId(coordinator.getUserId());
            dto.setCoordinatorName(coordinator.getFullName());
        });

        dto.setStartDate(project.getStartDate());
        dto.setEndDate(project.getEndDate());
        dto.setProjectStatus(project.getProjectStatus());
        return dto;
    }

    private java.util.Optional<User> resolveCoordinator(Project project) {
        return projectEngineerRepository
                .findByProjectProjectId(project.getProjectId())
                .stream()
                .sorted((left, right) -> {
                    boolean leftCoordinator = isCoordinator(left);
                    boolean rightCoordinator = isCoordinator(right);
                    if (leftCoordinator == rightCoordinator) {
                        return 0;
                    }
                    return leftCoordinator ? -1 : 1;
                })
                .map(ProjectEngineer::getEngineer)
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .or(() -> java.util.Optional.ofNullable(project.getProposal()).map(Proposal::getDesigner));
    }

    private boolean isCoordinator(ProjectEngineer assignment) {
        String assignedRole = assignment.getAssignedRole();
        if (assignedRole != null && assignedRole.toUpperCase().contains("COORDINATOR")) {
            return true;
        }

        User engineer = assignment.getEngineer();
        return engineer != null
                && engineer.getRole() != null
                && engineer.getRole().getRoleName() != null
                && engineer.getRole().getRoleName().toUpperCase().contains("COORDINATOR");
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

    private java.util.Optional<FeasibilityAnalysis> findScopedFeasibilityByRequirementId(UUID requirementId) {
        if (!currentUserContextService.isDesignHouse()) {
            return feasibilityAnalysisRepository.findByRequirementRequirementId(requirementId);
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return java.util.Optional.empty();
        }

        return feasibilityAnalysisRepository.findByRequirementRequirementIdAndAnalyst_Company_CompanyId(requirementId, companyId);
    }

    private List<Project> getScopedProjects() {
        if (!currentUserContextService.isDesignHouse()) {
            return projectRepository.findAll();
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return List.of();
        }

        return projectRepository.findDesignHouseProjectsByCompanyId(companyId);
    }

    private java.util.Optional<Project> findScopedProjectById(UUID projectId) {
        if (!currentUserContextService.isDesignHouse()) {
            return projectRepository.findById(projectId);
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return java.util.Optional.empty();
        }

        return projectRepository.findByProjectIdAndCompany_CompanyId(projectId, companyId);
    }

    private boolean matchesKeyword(Project project, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String needle = keyword.toLowerCase();
        return contains(project.getProjectId(), needle)
                || contains(project.getProjectName(), needle)
                || contains(project.getProjectDescription(), needle)
                || contains(project.getProjectStatus(), needle)
                || contains(project.getProposal() != null ? project.getProposal().getProposalTitle() : null, needle)
                || contains(resolveCoordinator(project).map(User::getFullName).orElse(null), needle);
    }

    private boolean contains(Object value, String needle) {
        return value != null && value.toString().toLowerCase().contains(needle);
    }

    private int compareProjects(Project left, Project right, String sortBy, String direction) {
        java.util.Comparator<Project> comparator;
        switch (sortBy) {
            case "projectName":
                comparator = java.util.Comparator.comparing(
                        item -> safeString(item.getProjectName()),
                        String.CASE_INSENSITIVE_ORDER);
                break;
            case "projectStatus":
                comparator = java.util.Comparator.comparing(
                        item -> safeString(item.getProjectStatus()),
                        String.CASE_INSENSITIVE_ORDER);
                break;
            case "endDate":
                comparator = java.util.Comparator.comparing(
                        item -> item.getEndDate() == null ? java.time.LocalDate.MAX : item.getEndDate());
                break;
            default:
                comparator = java.util.Comparator.comparing(
                        item -> item.getProjectId() == null ? "" : item.getProjectId().toString(),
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
