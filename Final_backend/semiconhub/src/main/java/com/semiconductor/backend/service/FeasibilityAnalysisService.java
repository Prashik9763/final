package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateFeasibilityAnalysisRequestDto;
import com.semiconductor.backend.dto.request.UpdateFeasibilityAnalysisRequestDto;
import com.semiconductor.backend.dto.response.FeasibilityAnalysisResponseDto;

public interface FeasibilityAnalysisService {

    FeasibilityAnalysisResponseDto createFeasibilityAnalysis(
            CreateFeasibilityAnalysisRequestDto request);

    FeasibilityAnalysisResponseDto getFeasibilityAnalysisById(
            UUID feasibilityId);
    FeasibilityAnalysisResponseDto getByRequirementId(
            UUID requirementId);

    List<FeasibilityAnalysisResponseDto> getAllFeasibilityAnalyses();

    FeasibilityAnalysisResponseDto updateFeasibilityAnalysis(
            UUID feasibilityId,
            UpdateFeasibilityAnalysisRequestDto request);

    void deleteFeasibilityAnalysis(
            UUID feasibilityId);

    Page<FeasibilityAnalysisResponseDto> getFeasibilityAnalyses(
            int page,
            int size,
            String sortBy,
            String direction,
            String keyword);
    
}


