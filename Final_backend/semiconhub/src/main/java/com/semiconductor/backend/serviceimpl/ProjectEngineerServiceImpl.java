package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import com.semiconductor.backend.service.ProjectEngineerService;

@Service
@Transactional
public class ProjectEngineerServiceImpl
        implements ProjectEngineerService {

    private final ProjectEngineerRepository repository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectEngineerServiceImpl(
            ProjectEngineerRepository repository,
            ProjectRepository projectRepository,
            UserRepository userRepository) {

        this.repository = repository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ProjectEngineerResponseDto createProjectEngineer(
            CreateProjectEngineerRequestDto request) {

        Project project =
                projectRepository.findById(
                        request.getProjectId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project not found"));

        User engineer =
                userRepository.findById(
                        request.getEngineerId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Engineer not found"));

        ProjectEngineer entity =
                new ProjectEngineer();

        entity.setProject(project);
        entity.setEngineer(engineer);
        entity.setAssignedRole(request.getAssignedRole());
        entity.setAllocationPercentage(
                request.getAllocationPercentage());

        return mapToResponse(
                repository.save(entity));
    }

    @Override
    public ProjectEngineerResponseDto getProjectEngineerById(
            UUID id) {

        return mapToResponse(
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project Engineer not found")));
    }

    @Override
    public List<ProjectEngineerResponseDto>
            getProjectEngineersByProjectId(
                    UUID projectId) {

        projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found"));

        return repository.findByProjectProjectId(projectId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ProjectEngineerResponseDto>
            getAllProjectEngineers() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectEngineerResponseDto updateProjectEngineer(
            UUID id,
            UpdateProjectEngineerRequestDto request) {

        ProjectEngineer entity =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project Engineer not found"));

        if (request.getAssignedRole() != null)
            entity.setAssignedRole(request.getAssignedRole());

        if (request.getAllocationPercentage() != null)
            entity.setAllocationPercentage(
                    request.getAllocationPercentage());

        return mapToResponse(
                repository.save(entity));
    }

    @Override
    public void deleteProjectEngineer(UUID id) {

        // ✅ FIX: prevent silent delete
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Project Engineer not found");
        }

        repository.deleteById(id);
    }

    @Override
    public Page<ProjectEngineerResponseDto> getProjectEngineers(
            int page,
            int size,
            String sortBy,
            String direction) {

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        direction.equalsIgnoreCase("desc")
                                ? Sort.by(sortBy).descending()
                                : Sort.by(sortBy).ascending());

        return repository.findAll(pageable)
                .map(this::mapToResponse);
    }

    private ProjectEngineerResponseDto mapToResponse(
            ProjectEngineer entity) {

        ProjectEngineerResponseDto dto =
                new ProjectEngineerResponseDto();

        dto.setProjectEngineerId(
                entity.getProjectEngineerId());

        dto.setProjectId(
                entity.getProject().getProjectId());

        dto.setProjectName(
                entity.getProject().getProjectName());

        dto.setEngineerId(
                entity.getEngineer().getUserId());

        dto.setEngineerName(
                entity.getEngineer().getFullName());

        dto.setAssignedRole(
                entity.getAssignedRole());

        dto.setAllocationPercentage(
                entity.getAllocationPercentage());

        return dto;
    }
}