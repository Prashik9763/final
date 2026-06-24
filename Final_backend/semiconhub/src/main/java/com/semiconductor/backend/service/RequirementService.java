package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateRequirementRequestDto;
import com.semiconductor.backend.dto.request.UpdateRequirementRequestDto;
import com.semiconductor.backend.dto.response.RequirementResponseDto;

public interface RequirementService {

    RequirementResponseDto createRequirement(
            CreateRequirementRequestDto request);

    RequirementResponseDto getRequirementById(
            UUID requirementId);

    List<RequirementResponseDto> getAllRequirements();

    RequirementResponseDto updateRequirement(
            UUID requirementId,
            UpdateRequirementRequestDto request);

    void deleteRequirement(
            UUID requirementId);

    Page<RequirementResponseDto> getRequirements(
            int page,
            int size,
            String sortBy,
            String direction);

    Page<RequirementResponseDto> searchRequirements(
            String keyword,
            int page,
            int size);

    Page<RequirementResponseDto> getRequirementsByCompany(
            UUID companyId,
            int page,
            int size);
    
    RequirementResponseDto saveDraftRequirement(
            CreateRequirementRequestDto request);

    RequirementResponseDto submitRequirement(
            UUID requirementId);
}


