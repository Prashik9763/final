package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateProjectRequestDto;
import com.semiconductor.backend.dto.request.UpdateProjectRequestDto;
import com.semiconductor.backend.dto.response.ProjectResponseDto;

public interface ProjectService {

    ProjectResponseDto createProject(
            CreateProjectRequestDto request);

    ProjectResponseDto getProjectById(
            UUID projectId);

    List<ProjectResponseDto> getAllProjects();

    ProjectResponseDto updateProject(
            UUID projectId,
            UpdateProjectRequestDto request);
    ProjectResponseDto updateProjectStatus(
            UUID projectId,
            String projectStatus);

    ProjectResponseDto completeProject(
            UUID projectId);

    void deleteProject(
            UUID projectId);

    Page<ProjectResponseDto> getProjects(
            int page,
            int size,
            String sortBy,
            String direction,
            String keyword);
}

