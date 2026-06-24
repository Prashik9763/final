package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateProjectEngineerRequestDto;
import com.semiconductor.backend.dto.request.UpdateProjectEngineerRequestDto;
import com.semiconductor.backend.dto.response.ProjectEngineerResponseDto;

public interface ProjectEngineerService {

    ProjectEngineerResponseDto createProjectEngineer(
            CreateProjectEngineerRequestDto request);

    ProjectEngineerResponseDto getProjectEngineerById(
            UUID projectEngineerId);

    List<ProjectEngineerResponseDto> getAllProjectEngineers();
    List<ProjectEngineerResponseDto>
    getProjectEngineersByProjectId(
            UUID projectId);

    ProjectEngineerResponseDto updateProjectEngineer(
            UUID projectEngineerId,
            UpdateProjectEngineerRequestDto request);

    void deleteProjectEngineer(
            UUID projectEngineerId);

    Page<ProjectEngineerResponseDto> getProjectEngineers(
            int page,
            int size,
            String sortBy,
            String direction);
}

