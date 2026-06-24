package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

@ExtendWith(MockitoExtension.class)
class CollaborationHubServiceImplTest {

    @Mock
    private CollaborationHubRepository repository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private CollaborationHubServiceImpl service;

    @Test
    void createCollaborationHub_ShouldReturnResponse() {

        UUID projectId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();

        CreateCollaborationHubRequestDto request =
                new CreateCollaborationHubRequestDto();

        request.setProjectId(projectId);
        request.setManufacturerCompanyId(companyId);
        request.setNdaStatus("SIGNED");

        Project project = new Project();
        project.setProjectId(projectId);
        project.setProjectName("Chip Design");

        Company company = new Company();
        company.setCompanyId(companyId);
        company.setCompanyName("Intel");

        CollaborationHub collaboration =
                new CollaborationHub();

        collaboration.setCollaborationId(
                UUID.randomUUID());

        collaboration.setProject(project);
        collaboration.setManufacturerCompany(company);
        collaboration.setNdaStatus("SIGNED");

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.of(project));

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(repository.save(any(CollaborationHub.class)))
                .thenReturn(collaboration);

        CollaborationHubResponseDto response =
                service.createCollaborationHub(request);

        assertNotNull(response);

        assertEquals(
                "SIGNED",
                response.getNdaStatus());
    }

    @Test
    void createCollaborationHub_WhenProjectNotFound_ShouldThrowException() {

        UUID projectId = UUID.randomUUID();

        CreateCollaborationHubRequestDto request =
                new CreateCollaborationHubRequestDto();

        request.setProjectId(projectId);

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createCollaborationHub(request));
    }

    @Test
    void createCollaborationHub_WhenCompanyNotFound_ShouldThrowException() {

        UUID projectId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();

        CreateCollaborationHubRequestDto request =
                new CreateCollaborationHubRequestDto();

        request.setProjectId(projectId);
        request.setManufacturerCompanyId(companyId);

        Project project = new Project();
        project.setProjectId(projectId);

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.of(project));

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createCollaborationHub(request));
    }

    @Test
    void getCollaborationHubById_ShouldReturnResponse() {

        UUID collaborationId = UUID.randomUUID();

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("Chip Design");

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Intel");

        CollaborationHub collaboration =
                new CollaborationHub();

        collaboration.setCollaborationId(
                collaborationId);

        collaboration.setProject(project);
        collaboration.setManufacturerCompany(company);

        when(repository.findById(collaborationId))
                .thenReturn(Optional.of(collaboration));

        CollaborationHubResponseDto response =
                service.getCollaborationHubById(
                        collaborationId);

        assertEquals(
                collaborationId,
                response.getCollaborationId());
    }

    @Test
    void getCollaborationHubById_WhenNotFound_ShouldThrowException() {

        UUID collaborationId = UUID.randomUUID();

        when(repository.findById(collaborationId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getCollaborationHubById(
                        collaborationId));
    }

    @Test
    void updateCollaborationHub_ShouldUpdateFields() {

        UUID collaborationId = UUID.randomUUID();

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("Chip Design");

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Intel");

        CollaborationHub collaboration =
                new CollaborationHub();

        collaboration.setCollaborationId(
                collaborationId);

        collaboration.setProject(project);
        collaboration.setManufacturerCompany(company);

        UpdateCollaborationHubRequestDto request =
                new UpdateCollaborationHubRequestDto();

        request.setNdaStatus("UPDATED");

        when(repository.findById(collaborationId))
                .thenReturn(Optional.of(collaboration));

        when(repository.save(any(CollaborationHub.class)))
                .thenReturn(collaboration);

        CollaborationHubResponseDto response =
                service.updateCollaborationHub(
                        collaborationId,
                        request);

        assertEquals(
                "UPDATED",
                response.getNdaStatus());
    }

    @Test
    void deleteCollaborationHub_ShouldCallRepository() {

        UUID collaborationId = UUID.randomUUID();

        when(repository.existsById(collaborationId))
                .thenReturn(true);

        service.deleteCollaborationHub(
                collaborationId);

        verify(repository)
                .deleteById(collaborationId);
    }

    @Test
    void deleteCollaborationHub_WhenNotFound_ShouldThrowException() {

        UUID collaborationId = UUID.randomUUID();

        when(repository.existsById(collaborationId))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteCollaborationHub(
                        collaborationId));
    }

    @Test
    void getAllCollaborationHubs_ShouldReturnList() {

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("Chip Design");

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Intel");

        CollaborationHub collaboration =
                new CollaborationHub();

        collaboration.setCollaborationId(
                UUID.randomUUID());

        collaboration.setProject(project);
        collaboration.setManufacturerCompany(company);

        when(repository.findAll())
                .thenReturn(
                        java.util.List.of(collaboration));

        assertEquals(
                1,
                service.getAllCollaborationHubs().size());
    }

    @Test
    void getCollaborationsByProject_ShouldReturnList() {

        UUID projectId = UUID.randomUUID();

        Project project = new Project();
        project.setProjectId(projectId);
        project.setProjectName("Chip Design");

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Intel");

        CollaborationHub collaboration =
                new CollaborationHub();

        collaboration.setCollaborationId(
                UUID.randomUUID());

        collaboration.setProject(project);
        collaboration.setManufacturerCompany(company);

        when(repository.findByProject_ProjectId(projectId))
                .thenReturn(
                        java.util.List.of(collaboration));

        assertEquals(
                1,
                service.getCollaborationsByProject(
                        projectId).size());
    }

    @Test
    void getCollaborationsByCompany_ShouldReturnList() {

        UUID companyId = UUID.randomUUID();

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("Chip Design");

        Company company = new Company();
        company.setCompanyId(companyId);
        company.setCompanyName("Intel");

        CollaborationHub collaboration =
                new CollaborationHub();

        collaboration.setCollaborationId(
                UUID.randomUUID());

        collaboration.setProject(project);
        collaboration.setManufacturerCompany(company);

        when(repository.findByManufacturerCompany_CompanyId(
                companyId))
                        .thenReturn(
                                java.util.List.of(collaboration));

        assertEquals(
                1,
                service.getCollaborationsByCompany(
                        companyId).size());
    }

    @Test
    void updateNdaStatus_ShouldUpdateStatus() {

        UUID collaborationId = UUID.randomUUID();

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("Chip Design");

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Intel");

        CollaborationHub collaboration =
                new CollaborationHub();

        collaboration.setCollaborationId(
                collaborationId);

        collaboration.setProject(project);
        collaboration.setManufacturerCompany(company);
        collaboration.setNdaStatus("PENDING");

        when(repository.findById(collaborationId))
                .thenReturn(Optional.of(collaboration));

        when(repository.save(any(CollaborationHub.class)))
                .thenReturn(collaboration);

        CollaborationHubResponseDto response =
                service.updateNdaStatus(
                        collaborationId,
                        "SIGNED");

        assertEquals(
                "SIGNED",
                response.getNdaStatus());
    }

    @Test
    void updateNdaStatus_WhenNotFound_ShouldThrowException() {

        UUID collaborationId = UUID.randomUUID();

        when(repository.findById(collaborationId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.updateNdaStatus(
                        collaborationId,
                        "SIGNED"));
    }
}