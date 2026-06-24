package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateProjectMilestoneRequestDto;
import com.semiconductor.backend.dto.request.UpdateProjectMilestoneRequestDto;
import com.semiconductor.backend.dto.response.ProjectMilestoneResponseDto;
import com.semiconductor.backend.entity.Project;
import com.semiconductor.backend.entity.ProjectMilestone;
import com.semiconductor.backend.repository.ProjectMilestoneRepository;
import com.semiconductor.backend.repository.ProjectRepository;
import com.semiconductor.backend.service.ProjectMilestoneService;

@Service
@Transactional
public class ProjectMilestoneServiceImpl
        implements ProjectMilestoneService {

    private final ProjectMilestoneRepository repository;
    private final ProjectRepository projectRepository;
    private final CurrentUserContextService currentUserContextService;

    public ProjectMilestoneServiceImpl(
            ProjectMilestoneRepository repository,
            ProjectRepository projectRepository,
            CurrentUserContextService currentUserContextService) {

        this.repository = repository;
        this.projectRepository = projectRepository;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public ProjectMilestoneResponseDto startProjectMilestone(
            UUID milestoneId) {

        ProjectMilestone milestone =
                findScopedMilestoneById(milestoneId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project milestone not found"));

        milestone.setMilestoneStatus("IN_PROGRESS");

        return mapToResponse(
                repository.save(milestone));
    }

    @Override
    public ProjectMilestoneResponseDto completeProjectMilestone(
            UUID milestoneId) {

        ProjectMilestone milestone =
                findScopedMilestoneById(milestoneId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project milestone not found"));

        milestone.setMilestoneStatus("COMPLETED");

        return mapToResponse(
                repository.save(milestone));
    }

    @Override
    public ProjectMilestoneResponseDto createProjectMilestone(
            CreateProjectMilestoneRequestDto request) {

        Project project =
                findScopedProjectById(request.getProjectId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project not found"));

        ProjectMilestone milestone =
                new ProjectMilestone();

        milestone.setProject(project);
        milestone.setMilestoneName(request.getMilestoneName());
        milestone.setMilestoneDescription(request.getMilestoneDescription());
        milestone.setTargetDate(request.getTargetDate());
        milestone.setMilestoneStatus(request.getMilestoneStatus());

        ProjectMilestone savedMilestone =
                repository.save(milestone);

        return mapToResponse(savedMilestone);
    }

    @Override
    public ProjectMilestoneResponseDto getProjectMilestoneById(
            UUID milestoneId) {

        ProjectMilestone milestone =
                findScopedMilestoneById(milestoneId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project milestone not found"));

        return mapToResponse(milestone);
    }

    @Override
    public List<ProjectMilestoneResponseDto>
            getAllProjectMilestones() {

        return getScopedMilestones()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectMilestoneResponseDto updateProjectMilestone(
            UUID milestoneId,
            UpdateProjectMilestoneRequestDto request) {

        ProjectMilestone milestone =
                findScopedMilestoneById(milestoneId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project milestone not found"));

        if (request.getMilestoneName() != null) {
            milestone.setMilestoneName(request.getMilestoneName());
        }

        if (request.getMilestoneDescription() != null) {
            milestone.setMilestoneDescription(request.getMilestoneDescription());
        }

        if (request.getTargetDate() != null) {
            milestone.setTargetDate(request.getTargetDate());
        }

        if (request.getMilestoneStatus() != null) {
            milestone.setMilestoneStatus(request.getMilestoneStatus());
        }

        ProjectMilestone updatedMilestone =
                repository.save(milestone);

        return mapToResponse(updatedMilestone);
    }

    @Override
    public void deleteProjectMilestone(UUID milestoneId) {

        // ✅ FIX: prevent silent delete (extra safety, even though you already checked)
        ProjectMilestone milestone =
                findScopedMilestoneById(milestoneId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project milestone not found"));

        repository.delete(milestone);
    }

    @Override
    public Page<ProjectMilestoneResponseDto>
            getProjectMilestones(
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

        if (!currentUserContextService.isDesignHouse()) {
            return Page.empty(pageable);
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return Page.empty(pageable);
        }

        return repository.findByProject_Company_CompanyId(companyId, pageable)
                .map(this::mapToResponse);
    }

    private List<ProjectMilestone> getScopedMilestones() {
        if (!currentUserContextService.isDesignHouse()) {
            return List.of();
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return List.of();
        }

        return repository.findByProject_Company_CompanyId(companyId);
    }

    private java.util.Optional<ProjectMilestone> findScopedMilestoneById(UUID milestoneId) {
        if (!currentUserContextService.isDesignHouse()) {
            return java.util.Optional.empty();
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return java.util.Optional.empty();
        }

        return repository.findByMilestoneIdAndProject_Company_CompanyId(milestoneId, companyId);
    }

    private java.util.Optional<Project> findScopedProjectById(UUID projectId) {
        if (!currentUserContextService.isDesignHouse()) {
            return java.util.Optional.empty();
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return java.util.Optional.empty();
        }

        return projectRepository.findDesignHouseProjectsByCompanyId(companyId)
                .stream()
                .filter(project -> projectId.equals(project.getProjectId()))
                .findFirst();
    }

    private ProjectMilestoneResponseDto mapToResponse(
            ProjectMilestone milestone) {

        ProjectMilestoneResponseDto dto =
                new ProjectMilestoneResponseDto();

        dto.setMilestoneId(milestone.getMilestoneId());
        dto.setProjectId(milestone.getProject().getProjectId());
        dto.setProjectName(milestone.getProject().getProjectName());
        dto.setMilestoneName(milestone.getMilestoneName());
        dto.setMilestoneDescription(milestone.getMilestoneDescription());
        dto.setTargetDate(milestone.getTargetDate());
        dto.setMilestoneStatus(milestone.getMilestoneStatus());

        return dto;
    }
}
