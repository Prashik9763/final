package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateProjectEngineerRequestDto;
import com.semiconductor.backend.dto.request.UpdateProjectEngineerRequestDto;
import com.semiconductor.backend.dto.response.ProjectEngineerResponseDto;
import com.semiconductor.backend.entity.Project;
import com.semiconductor.backend.entity.ProjectEngineer;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.ProjectEngineerRepository;
import com.semiconductor.backend.repository.ProjectRepository;
import com.semiconductor.backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class ProjectEngineerServiceImplTest {

    @Mock
    private ProjectEngineerRepository repository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectEngineerServiceImpl service;

    @Test
    void createProjectEngineer_ShouldReturnResponse() {

        UUID projectId = UUID.randomUUID();
        UUID engineerId = UUID.randomUUID();

        CreateProjectEngineerRequestDto request =
                new CreateProjectEngineerRequestDto();

        request.setProjectId(projectId);
        request.setEngineerId(engineerId);
        request.setAssignedRole("DESIGNER");
        request.setAllocationPercentage(100);

        Project project = new Project();
        project.setProjectId(projectId);
        project.setProjectName("AI Chip Project");

        User engineer = new User();
        engineer.setUserId(engineerId);
        engineer.setFullName("John Doe");

        ProjectEngineer entity = new ProjectEngineer();
        entity.setProjectEngineerId(UUID.randomUUID());
        entity.setProject(project);
        entity.setEngineer(engineer);
        entity.setAssignedRole("DESIGNER");
        entity.setAllocationPercentage(100);

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.of(project));

        when(userRepository.findById(engineerId))
                .thenReturn(Optional.of(engineer));

        when(repository.save(any(ProjectEngineer.class)))
                .thenReturn(entity);

        ProjectEngineerResponseDto response =
                service.createProjectEngineer(request);

        assertNotNull(response);
        assertEquals("DESIGNER",
                response.getAssignedRole());
        assertEquals(100,
                response.getAllocationPercentage());
    }

    @Test
    void createProjectEngineer_WhenProjectNotFound_ShouldThrowException() {

        UUID projectId = UUID.randomUUID();

        CreateProjectEngineerRequestDto request =
                new CreateProjectEngineerRequestDto();

        request.setProjectId(projectId);

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createProjectEngineer(request));
    }

    @Test
    void createProjectEngineer_WhenEngineerNotFound_ShouldThrowException() {

        UUID projectId = UUID.randomUUID();
        UUID engineerId = UUID.randomUUID();

        Project project = new Project();
        project.setProjectId(projectId);

        CreateProjectEngineerRequestDto request =
                new CreateProjectEngineerRequestDto();

        request.setProjectId(projectId);
        request.setEngineerId(engineerId);

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.of(project));

        when(userRepository.findById(engineerId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createProjectEngineer(request));
    }

    @Test
    void getProjectEngineerById_ShouldReturnResponse() {

        UUID id = UUID.randomUUID();

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("AI Project");

        User engineer = new User();
        engineer.setUserId(UUID.randomUUID());
        engineer.setFullName("John Doe");

        ProjectEngineer entity =
                new ProjectEngineer();

        entity.setProjectEngineerId(id);
        entity.setProject(project);
        entity.setEngineer(engineer);
        entity.setAssignedRole("LEAD");
        entity.setAllocationPercentage(80);

        when(repository.findById(id))
                .thenReturn(Optional.of(entity));

        ProjectEngineerResponseDto response =
                service.getProjectEngineerById(id);

        assertNotNull(response);
        assertEquals(id,
                response.getProjectEngineerId());
    }

    @Test
    void getProjectEngineerById_WhenNotFound_ShouldThrowException() {

        UUID id = UUID.randomUUID();

        when(repository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getProjectEngineerById(id));
    }

    @Test
    void updateProjectEngineer_ShouldUpdateFields() {

        UUID id = UUID.randomUUID();

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("AI Project");

        User engineer = new User();
        engineer.setUserId(UUID.randomUUID());
        engineer.setFullName("John Doe");

        ProjectEngineer entity =
                new ProjectEngineer();

        entity.setProjectEngineerId(id);
        entity.setProject(project);
        entity.setEngineer(engineer);

        UpdateProjectEngineerRequestDto request =
                new UpdateProjectEngineerRequestDto();

        request.setAssignedRole("LEAD");
        request.setAllocationPercentage(80);

        when(repository.findById(id))
                .thenReturn(Optional.of(entity));

        when(repository.save(any(ProjectEngineer.class)))
                .thenReturn(entity);

        ProjectEngineerResponseDto response =
                service.updateProjectEngineer(id, request);

        assertEquals("LEAD",
                response.getAssignedRole());

        assertEquals(80,
                response.getAllocationPercentage());
    }

    @Test
    void updateProjectEngineer_WhenNotFound_ShouldThrowException() {

        UUID id = UUID.randomUUID();

        UpdateProjectEngineerRequestDto request =
                new UpdateProjectEngineerRequestDto();

        when(repository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.updateProjectEngineer(id, request));
    }

    @Test
    void deleteProjectEngineer_ShouldCallRepository() {

        UUID id = UUID.randomUUID();

        when(repository.existsById(id))
                .thenReturn(true);

        service.deleteProjectEngineer(id);

        verify(repository)
                .deleteById(id);
    }

    @Test
    void deleteProjectEngineer_WhenNotFound_ShouldThrowException() {

        UUID id = UUID.randomUUID();

        when(repository.existsById(id))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteProjectEngineer(id));

        verify(repository, never())
                .deleteById(any());
    }

    @Test
    void getAllProjectEngineers_ShouldReturnList() {

        Project project = new Project();
        project.setProjectId(UUID.randomUUID());
        project.setProjectName("AI Project");

        User engineer = new User();
        engineer.setUserId(UUID.randomUUID());
        engineer.setFullName("John Doe");

        ProjectEngineer entity =
                new ProjectEngineer();

        entity.setProjectEngineerId(
                UUID.randomUUID());

        entity.setProject(project);
        entity.setEngineer(engineer);

        when(repository.findAll())
                .thenReturn(List.of(entity));

        List<ProjectEngineerResponseDto> response =
                service.getAllProjectEngineers();

        assertEquals(1,
                response.size());
    }

    @Test
    void getProjectEngineersByProjectId_ShouldReturnList() {

        UUID projectId = UUID.randomUUID();

        Project project = new Project();
        project.setProjectId(projectId);
        project.setProjectName("AI Project");

        User engineer = new User();
        engineer.setUserId(UUID.randomUUID());
        engineer.setFullName("John Doe");

        ProjectEngineer entity =
                new ProjectEngineer();

        entity.setProjectEngineerId(UUID.randomUUID());
        entity.setProject(project);
        entity.setEngineer(engineer);

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.of(project));

        when(repository.findByProjectProjectId(projectId))
                .thenReturn(List.of(entity));

        List<ProjectEngineerResponseDto> response =
                service.getProjectEngineersByProjectId(projectId);

        assertEquals(1,
                response.size());
    }
}