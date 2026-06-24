package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateProjectMilestoneRequestDto;
import com.semiconductor.backend.dto.request.UpdateProjectMilestoneRequestDto;
import com.semiconductor.backend.dto.response.ProjectMilestoneResponseDto;

public interface ProjectMilestoneService {

    ProjectMilestoneResponseDto createProjectMilestone(
            CreateProjectMilestoneRequestDto request);

    ProjectMilestoneResponseDto getProjectMilestoneById(
            UUID milestoneId);

    List<ProjectMilestoneResponseDto> getAllProjectMilestones();

    ProjectMilestoneResponseDto updateProjectMilestone(
            UUID milestoneId,
            UpdateProjectMilestoneRequestDto request);
    ProjectMilestoneResponseDto startProjectMilestone(
            UUID milestoneId);

    ProjectMilestoneResponseDto completeProjectMilestone(
            UUID milestoneId);

    void deleteProjectMilestone(
            UUID milestoneId);

    Page<ProjectMilestoneResponseDto> getProjectMilestones(
            int page,
            int size,
            String sortBy,
            String direction);
}


