package com.semiconductor.backend.serviceimpl;


import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateCollaborationHubRequestDto;
import com.semiconductor.backend.dto.request.UpdateCollaborationHubRequestDto;
import com.semiconductor.backend.dto.response.CollaborationHubResponseDto;
import com.semiconductor.backend.entity.CollaborationHub;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Project;
import com.semiconductor.backend.repository.CollaborationHubRepository;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.ProjectRepository;
import com.semiconductor.backend.service.CollaborationHubService;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CollaborationHubServiceImpl
        implements CollaborationHubService {

    private final CollaborationHubRepository repository;

    private final ProjectRepository projectRepository;

    private final CompanyRepository companyRepository;
    private final CurrentUserContextService currentUserContextService;

    public CollaborationHubServiceImpl(
            CollaborationHubRepository repository,
            ProjectRepository projectRepository,
            CompanyRepository companyRepository,
            CurrentUserContextService currentUserContextService) {

        this.repository = repository;
        this.projectRepository = projectRepository;
        this.companyRepository = companyRepository;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public CollaborationHubResponseDto createCollaborationHub(
            CreateCollaborationHubRequestDto request) {

        Project project =
                findScopedProjectById(
                        request.getProjectId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project not found"));

        Company company =
                companyRepository.findById(
                        request.getManufacturerCompanyId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Company not found"));

        CollaborationHub collaboration =
                new CollaborationHub();

        collaboration.setProject(project);
        collaboration.setManufacturerCompany(company);
        collaboration.setNdaStatus(request.getNdaStatus());
        collaboration.setSecureFilePath(request.getSecureFilePath());
        collaboration.setCommunicationNotes(
                request.getCommunicationNotes());
        collaboration.setCollaborationStatus(
                request.getCollaborationStatus());

        return mapToResponse(
                repository.save(collaboration));
    }

    @Override
    public CollaborationHubResponseDto getCollaborationHubById(
            UUID collaborationId) {

        CollaborationHub collaboration =
                findScopedCollaborationById(collaborationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Collaboration not found"));

        return mapToResponse(collaboration);
    }

    @Override
    public List<CollaborationHubResponseDto>
            getAllCollaborationHubs() {

        return getScopedCollaborations()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CollaborationHubResponseDto updateCollaborationHub(
            UUID collaborationId,
            UpdateCollaborationHubRequestDto request) {

        CollaborationHub collaboration =
                findScopedCollaborationById(collaborationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Collaboration not found"));

        if (request.getNdaStatus() != null) {
            collaboration.setNdaStatus(
                    request.getNdaStatus());
        }

        if (request.getSecureFilePath() != null) {
            collaboration.setSecureFilePath(
                    request.getSecureFilePath());
        }

        if (request.getCommunicationNotes() != null) {
            collaboration.setCommunicationNotes(
                    request.getCommunicationNotes());
        }

        if (request.getCollaborationStatus() != null) {
            collaboration.setCollaborationStatus(
                    request.getCollaborationStatus());
        }

        return mapToResponse(
                repository.save(collaboration));
    }

    @Override
    public void deleteCollaborationHub(UUID collaborationId) {

        if (findScopedCollaborationById(collaborationId).isEmpty()) {
            throw new ResourceNotFoundException("Collaboration not found");
        }

        repository.deleteById(collaborationId);
    }

    private CollaborationHubResponseDto mapToResponse(
            CollaborationHub collaboration) {

        CollaborationHubResponseDto dto =
                new CollaborationHubResponseDto();

        dto.setCollaborationId(
                collaboration.getCollaborationId());

        dto.setProjectId(
                collaboration.getProject()
                        .getProjectId());

        dto.setProjectName(
                collaboration.getProject()
                        .getProjectName());

        dto.setManufacturerCompanyId(
                collaboration.getManufacturerCompany()
                        .getCompanyId());

        dto.setManufacturerCompanyName(
                collaboration.getManufacturerCompany()
                        .getCompanyName());

        dto.setNdaStatus(
                collaboration.getNdaStatus());

        dto.setSecureFilePath(
                collaboration.getSecureFilePath());

        dto.setCommunicationNotes(
                collaboration.getCommunicationNotes());

        dto.setCollaborationStatus(
                collaboration.getCollaborationStatus());

        return dto;
    }
    
    @Override
    public List<CollaborationHubResponseDto>
            getCollaborationsByProject(
                    UUID projectId) {

        if (currentUserContextService.isDesignHouse()) {
            return getCollaborationsForCurrentCompany().stream()
                    .filter(collaboration -> collaboration.getProject() != null
                            && projectId.equals(collaboration.getProject().getProjectId()))
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }

        return repository
                .findByProject_ProjectId(
                        projectId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<CollaborationHubResponseDto>
            getCollaborationsByCompany(
                    UUID companyId) {

        if (currentUserContextService.isDesignHouse()) {
            return getCollaborationsForCurrentCompany()
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }

        return repository
                .findByManufacturerCompany_CompanyId(
                        companyId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public CollaborationHubResponseDto updateNdaStatus(
            UUID collaborationId,
            String ndaStatus) {

        CollaborationHub collaboration =
                findScopedCollaborationById(
                        collaborationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Collaboration not found"));

        collaboration.setNdaStatus(
                ndaStatus);

        return mapToResponse(
                repository.save(
                        collaboration));
    }

    private java.util.Optional<Project> findScopedProjectById(UUID projectId) {
        if (!currentUserContextService.isDesignHouse()) {
            return projectRepository.findById(projectId);
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return java.util.Optional.empty();
        }

        return projectRepository.findDesignHouseProjectsByCompanyId(companyId).stream()
                .filter(project -> projectId.equals(project.getProjectId()))
                .findFirst();
    }

    private List<CollaborationHub> getScopedCollaborations() {
        if (!currentUserContextService.isDesignHouse()) {
            return repository.findAll();
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return List.of();
        }

        return getCollaborationsForCurrentCompany();
    }

    private List<CollaborationHub> getCollaborationsForCurrentCompany() {
        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return List.of();
        }

        List<Project> projects = projectRepository.findDesignHouseProjectsByCompanyId(companyId);
        if (projects.isEmpty()) {
            return List.of();
        }

        return repository.findByProject_ProjectIdIn(
                projects.stream()
                        .map(Project::getProjectId)
                        .collect(Collectors.toList()));
    }

    private java.util.Optional<CollaborationHub> findScopedCollaborationById(UUID collaborationId) {
        if (!currentUserContextService.isDesignHouse()) {
            return repository.findById(collaborationId);
        }

        return getCollaborationsForCurrentCompany().stream()
                .filter(collaboration -> collaborationId.equals(collaboration.getCollaborationId()))
                .findFirst();
    }
}

