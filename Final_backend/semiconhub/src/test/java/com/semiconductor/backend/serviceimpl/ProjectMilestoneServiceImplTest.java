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

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateProjectMilestoneRequestDto;
import com.semiconductor.backend.dto.request.UpdateProjectMilestoneRequestDto;
import com.semiconductor.backend.dto.response.ProjectMilestoneResponseDto;
import com.semiconductor.backend.entity.Project;
import com.semiconductor.backend.entity.ProjectMilestone;
import com.semiconductor.backend.repository.ProjectMilestoneRepository;
import com.semiconductor.backend.repository.ProjectRepository;

@ExtendWith(MockitoExtension.class)
class ProjectMilestoneServiceImplTest {

    @Mock
    private ProjectMilestoneRepository repository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectMilestoneServiceImpl service;

    @Test
    void createProjectMilestone_ShouldReturnResponse() {

        UUID projectId = UUID.randomUUID();

        CreateProjectMilestoneRequestDto request =
                new CreateProjectMilestoneRequestDto();

        request.setProjectId(projectId);
        request.setMilestoneName("Design Phase");
        request.setMilestoneDescription("Complete design");
        request.setTargetDate(LocalDate.now());
        request.setMilestoneStatus("OPEN");

        Project project = new Project();
        project.setProjectId(projectId);
        project.setProjectName("AI Chip");

        ProjectMilestone milestone =
                new ProjectMilestone();

        milestone.setMilestoneId(UUID.randomUUID());
        milestone.setProject(project);
        milestone.setMilestoneName("Design Phase");

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.of(project));

        when(repository.save(any(ProjectMilestone.class)))
                .thenReturn(milestone);

        ProjectMilestoneResponseDto response =
                service.createProjectMilestone(request);

        assertNotNull(response);

        assertEquals(
                "Design Phase",
                response.getMilestoneName());
    }

    @Test
    void createProjectMilestone_WhenProjectNotFound_ShouldThrowException() {

        UUID projectId = UUID.randomUUID();

        CreateProjectMilestoneRequestDto request =
                new CreateProjectMilestoneRequestDto();

        request.setProjectId(projectId);

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createProjectMilestone(request));
    }

    @Test
    void getProjectMilestoneById_ShouldReturnResponse() {

        UUID milestoneId = UUID.randomUUID();

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("AI Chip");

        ProjectMilestone milestone =
                new ProjectMilestone();

        milestone.setMilestoneId(milestoneId);
        milestone.setProject(project);

        when(repository.findById(milestoneId))
                .thenReturn(Optional.of(milestone));

        ProjectMilestoneResponseDto response =
                service.getProjectMilestoneById(
                        milestoneId);

        assertEquals(
                milestoneId,
                response.getMilestoneId());
    }

    @Test
    void getProjectMilestoneById_WhenNotFound_ShouldThrowException() {

        UUID milestoneId = UUID.randomUUID();

        when(repository.findById(milestoneId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getProjectMilestoneById(
                        milestoneId));
    }

    @Test
    void updateProjectMilestone_ShouldUpdateFields() {

        UUID milestoneId = UUID.randomUUID();

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("AI Chip");

        ProjectMilestone milestone =
                new ProjectMilestone();

        milestone.setMilestoneId(milestoneId);
        milestone.setProject(project);

        UpdateProjectMilestoneRequestDto request =
                new UpdateProjectMilestoneRequestDto();

        request.setMilestoneName("Testing Phase");

        when(repository.findById(milestoneId))
                .thenReturn(Optional.of(milestone));

        when(repository.save(any(ProjectMilestone.class)))
                .thenReturn(milestone);

        ProjectMilestoneResponseDto response =
                service.updateProjectMilestone(
                        milestoneId,
                        request);

        assertEquals(
                "Testing Phase",
                response.getMilestoneName());
    }
@Test
    void deleteProjectMilestone_ShouldDeleteEntity() {

        UUID milestoneId = UUID.randomUUID();

        ProjectMilestone milestone =
                new ProjectMilestone();

        milestone.setMilestoneId(milestoneId);

        when(repository.existsById(milestoneId))
                .thenReturn(true);

        when(repository.findById(milestoneId))
                .thenReturn(Optional.of(milestone));

        service.deleteProjectMilestone(milestoneId);

        verify(repository)
                .delete(milestone);
    }

    @Test
    void deleteProjectMilestone_WhenNotFound_ShouldThrowException() {

        UUID milestoneId = UUID.randomUUID();

        when(repository.existsById(milestoneId))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteProjectMilestone(
                        milestoneId));
    }

    @Test
    void getAllProjectMilestones_ShouldReturnList() {

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("AI Chip");

        ProjectMilestone milestone =
                new ProjectMilestone();

        milestone.setMilestoneId(UUID.randomUUID());
        milestone.setProject(project);

        when(repository.findAll())
                .thenReturn(List.of(milestone));

        assertEquals(
                1,
                service.getAllProjectMilestones().size());
    }

@Test
    void startProjectMilestone_ShouldUpdateStatus() {

        UUID milestoneId = UUID.randomUUID();

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("AI Chip");

        ProjectMilestone milestone =
                new ProjectMilestone();

        milestone.setMilestoneId(milestoneId);
        milestone.setProject(project);
        milestone.setMilestoneStatus("OPEN");

        when(repository.findById(milestoneId))
                .thenReturn(Optional.of(milestone));

        when(repository.save(any(ProjectMilestone.class)))
                .thenReturn(milestone);

        ProjectMilestoneResponseDto response =
                service.startProjectMilestone(
                        milestoneId);

        assertEquals(
                "IN_PROGRESS",
                response.getMilestoneStatus());
    }

    @Test
    void completeProjectMilestone_ShouldUpdateStatus() {

        UUID milestoneId = UUID.randomUUID();

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("AI Chip");

        ProjectMilestone milestone =
                new ProjectMilestone();

        milestone.setMilestoneId(milestoneId);
        milestone.setProject(project);
        milestone.setMilestoneStatus("IN_PROGRESS");

        when(repository.findById(milestoneId))
                .thenReturn(Optional.of(milestone));

        when(repository.save(any(ProjectMilestone.class)))
                .thenReturn(milestone);

        ProjectMilestoneResponseDto response =
                service.completeProjectMilestone(
                        milestoneId);

        assertEquals(
                "COMPLETED",
                response.getMilestoneStatus());
    }

    @Test
    void getProjectMilestones_ShouldReturnPage() {

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("AI Chip");

        ProjectMilestone milestone =
                new ProjectMilestone();

        milestone.setMilestoneId(UUID.randomUUID());
        milestone.setProject(project);

        Page<ProjectMilestone> page =
                new PageImpl<>(List.of(milestone));

        when(repository.findAll(any(Pageable.class)))
                .thenReturn(page);

        Page<ProjectMilestoneResponseDto> response =
                service.getProjectMilestones(
                        0,
                        10,
                        "milestoneName",
                        "asc");

        assertEquals(
                1,
                response.getTotalElements());
    }
}