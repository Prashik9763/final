package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateProjectRequestDto;
import com.semiconductor.backend.dto.request.UpdateProjectRequestDto;
import com.semiconductor.backend.dto.response.ProjectResponseDto;
import com.semiconductor.backend.entity.Project;
import com.semiconductor.backend.entity.Proposal;
import com.semiconductor.backend.repository.ProjectRepository;
import com.semiconductor.backend.repository.ProposalRepository;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProposalRepository proposalRepository;

    @InjectMocks
    private ProjectServiceImpl service;

    @Test
    void createProject_ShouldReturnResponse() {

        UUID proposalId = UUID.randomUUID();

        CreateProjectRequestDto request =
                new CreateProjectRequestDto();

        request.setProposalId(proposalId);
        request.setProjectName("AI Chip Project");

        Proposal proposal = new Proposal();
        proposal.setProposalId(proposalId);
        proposal.setProposalTitle("AI Proposal");

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProposal(proposal);
        project.setProjectName("AI Chip Project");

        when(proposalRepository.findById(proposalId))
                .thenReturn(Optional.of(proposal));

        when(projectRepository.save(any(Project.class)))
                .thenReturn(project);

        ProjectResponseDto response =
                service.createProject(request);

        assertNotNull(response);

        assertEquals(
                "AI Chip Project",
                response.getProjectName());
    }

    @Test
    void createProject_WhenProposalNotFound_ShouldThrowException() {

        UUID proposalId = UUID.randomUUID();

        CreateProjectRequestDto request =
                new CreateProjectRequestDto();

        request.setProposalId(proposalId);

        when(proposalRepository.findById(proposalId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createProject(request));
    }

    @Test
    void getProjectById_ShouldReturnResponse() {

        UUID projectId = UUID.randomUUID();

        Proposal proposal = new Proposal();
        proposal.setProposalId(UUID.randomUUID());
        proposal.setProposalTitle("Test Proposal");

        Project project = new Project();
        project.setProjectId(projectId);
        project.setProposal(proposal);

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.of(project));

        ProjectResponseDto response =
                service.getProjectById(projectId);

        assertEquals(
                projectId,
                response.getProjectId());
    }

    @Test
    void getProjectById_WhenNotFound_ShouldThrowException() {

        UUID projectId = UUID.randomUUID();

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getProjectById(projectId));
    }

    @Test
    void updateProject_ShouldUpdateFields() {

        UUID projectId = UUID.randomUUID();

        Proposal proposal = new Proposal();
        proposal.setProposalId(UUID.randomUUID());
        proposal.setProposalTitle("Test Proposal");

        Project project = new Project();
        project.setProjectId(projectId);
        project.setProposal(proposal);

        UpdateProjectRequestDto request =
                new UpdateProjectRequestDto();

        request.setProjectName("Updated Project");
        request.setProjectStatus("IN_PROGRESS");
        request.setStartDate(LocalDate.now());

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.of(project));

        when(projectRepository.save(any(Project.class)))
                .thenReturn(project);

        ProjectResponseDto response =
                service.updateProject(
                        projectId,
                        request);

        assertEquals(
                "Updated Project",
                response.getProjectName());

        assertEquals(
                "IN_PROGRESS",
                response.getProjectStatus());
    }

    @Test
    void deleteProject_ShouldCallRepository() {

        UUID projectId = UUID.randomUUID();

        when(projectRepository.existsById(projectId))
                .thenReturn(true);

        service.deleteProject(projectId);

        verify(projectRepository)
                .deleteById(projectId);
    }

    @Test
    void deleteProject_WhenProjectNotFound_ShouldThrowException() {

        UUID projectId = UUID.randomUUID();

        when(projectRepository.existsById(projectId))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteProject(projectId));
    }

    @Test
    void getAllProjects_ShouldReturnList() {

        Proposal proposal = new Proposal();
        proposal.setProposalId(UUID.randomUUID());
        proposal.setProposalTitle("Test Proposal");

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProposal(proposal);

        when(projectRepository.findAll())
                .thenReturn(List.of(project));

        List<ProjectResponseDto> result =
                service.getAllProjects();

        assertEquals(
                1,
                result.size());
    }
}