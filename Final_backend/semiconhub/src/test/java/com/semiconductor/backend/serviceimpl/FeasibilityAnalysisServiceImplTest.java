package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateFeasibilityAnalysisRequestDto;
import com.semiconductor.backend.dto.request.UpdateFeasibilityAnalysisRequestDto;
import com.semiconductor.backend.dto.response.FeasibilityAnalysisResponseDto;
import com.semiconductor.backend.entity.FeasibilityAnalysis;
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.FeasibilityAnalysisRepository;
import com.semiconductor.backend.repository.RequirementRepository;
import com.semiconductor.backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class FeasibilityAnalysisServiceImplTest {

    @Mock
    private FeasibilityAnalysisRepository repository;

    @Mock
    private RequirementRepository requirementRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FeasibilityAnalysisServiceImpl service;

    @Test
    void createFeasibilityAnalysis_ShouldReturnResponse() {

        UUID requirementId = UUID.randomUUID();
        UUID analystId = UUID.randomUUID();

        CreateFeasibilityAnalysisRequestDto request =
                new CreateFeasibilityAnalysisRequestDto();

        request.setRequirementId(requirementId);
        request.setAnalystId(analystId);
        request.setFeasibilityStatus("APPROVED");

        Requirement requirement = new Requirement();
        requirement.setRequirementId(requirementId);
        requirement.setTitle("ASIC Requirement");

        User analyst = new User();
        analyst.setUserId(analystId);
        analyst.setFullName("Engineer");

        FeasibilityAnalysis analysis =
                new FeasibilityAnalysis();

        analysis.setFeasibilityId(UUID.randomUUID());
        analysis.setRequirement(requirement);
        analysis.setAnalyst(analyst);
        analysis.setFeasibilityStatus("APPROVED");

        when(requirementRepository.findById(requirementId))
                .thenReturn(Optional.of(requirement));

        when(userRepository.findById(analystId))
                .thenReturn(Optional.of(analyst));

        when(repository.save(any(FeasibilityAnalysis.class)))
                .thenReturn(analysis);

        FeasibilityAnalysisResponseDto response =
                service.createFeasibilityAnalysis(request);

        assertNotNull(response);
        assertEquals("APPROVED",
                response.getFeasibilityStatus());
    }

    @Test
    void createFeasibilityAnalysis_WhenRequirementNotFound_ShouldThrowException() {

        UUID requirementId = UUID.randomUUID();

        CreateFeasibilityAnalysisRequestDto request =
                new CreateFeasibilityAnalysisRequestDto();

        request.setRequirementId(requirementId);

        when(requirementRepository.findById(requirementId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createFeasibilityAnalysis(request));
    }

    @Test
    void createFeasibilityAnalysis_WhenAnalystNotFound_ShouldThrowException() {

        UUID requirementId = UUID.randomUUID();
        UUID analystId = UUID.randomUUID();

        Requirement requirement = new Requirement();
        requirement.setRequirementId(requirementId);
        requirement.setTitle("ASIC Requirement");

        CreateFeasibilityAnalysisRequestDto request =
                new CreateFeasibilityAnalysisRequestDto();

        request.setRequirementId(requirementId);
        request.setAnalystId(analystId);

        when(requirementRepository.findById(requirementId))
                .thenReturn(Optional.of(requirement));

        when(userRepository.findById(analystId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createFeasibilityAnalysis(request));
    }

    @Test
    void getFeasibilityAnalysisById_ShouldReturnResponse() {

        UUID analysisId = UUID.randomUUID();

        Requirement requirement = new Requirement();
        requirement.setRequirementId(UUID.randomUUID());
        requirement.setTitle("ASIC Requirement");

        User analyst = new User();
        analyst.setUserId(UUID.randomUUID());
        analyst.setFullName("Engineer");

        FeasibilityAnalysis analysis =
                new FeasibilityAnalysis();

        analysis.setFeasibilityId(analysisId);
        analysis.setRequirement(requirement);
        analysis.setAnalyst(analyst);

        when(repository.findById(analysisId))
                .thenReturn(Optional.of(analysis));

        FeasibilityAnalysisResponseDto response =
                service.getFeasibilityAnalysisById(
                        analysisId);

        assertEquals(
                analysisId,
                response.getFeasibilityId());
    }

    @Test
    void updateFeasibilityAnalysis_ShouldUpdateFields() {

        UUID analysisId = UUID.randomUUID();

        Requirement requirement = new Requirement();
        requirement.setRequirementId(UUID.randomUUID());
        requirement.setTitle("ASIC Requirement");

        User analyst = new User();
        analyst.setUserId(UUID.randomUUID());
        analyst.setFullName("Engineer");

        FeasibilityAnalysis analysis =
                new FeasibilityAnalysis();

        analysis.setFeasibilityId(analysisId);
        analysis.setRequirement(requirement);
        analysis.setAnalyst(analyst);

        UpdateFeasibilityAnalysisRequestDto request =
                new UpdateFeasibilityAnalysisRequestDto();

        request.setEstimatedCost(
                BigDecimal.valueOf(10000));

        when(repository.findById(analysisId))
                .thenReturn(Optional.of(analysis));

        when(repository.save(any(FeasibilityAnalysis.class)))
                .thenReturn(analysis);

        FeasibilityAnalysisResponseDto response =
                service.updateFeasibilityAnalysis(
                        analysisId,
                        request);

        assertEquals(
                BigDecimal.valueOf(10000),
                response.getEstimatedCost());
    }

    @Test
    void deleteFeasibilityAnalysis_ShouldCallRepository() {

        UUID analysisId = UUID.randomUUID();

        when(repository.existsById(analysisId))
                .thenReturn(true);

        service.deleteFeasibilityAnalysis(analysisId);

        verify(repository)
                .deleteById(analysisId);
    }

    @Test
    void deleteFeasibilityAnalysis_WhenNotFound_ShouldThrowException() {

        UUID analysisId = UUID.randomUUID();

        when(repository.existsById(analysisId))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteFeasibilityAnalysis(
                        analysisId));

        verify(repository, never())
                .deleteById(any());
    }

    @Test
    void getAllFeasibilityAnalyses_ShouldReturnList() {

        Requirement requirement = new Requirement();
        requirement.setRequirementId(UUID.randomUUID());
        requirement.setTitle("ASIC Requirement");

        User analyst = new User();
        analyst.setUserId(UUID.randomUUID());
        analyst.setFullName("Engineer");

        FeasibilityAnalysis analysis =
                new FeasibilityAnalysis();

        analysis.setFeasibilityId(UUID.randomUUID());
        analysis.setRequirement(requirement);
        analysis.setAnalyst(analyst);

        when(repository.findAll())
                .thenReturn(java.util.List.of(analysis));

        assertEquals(
                1,
                service.getAllFeasibilityAnalyses().size());
    }
}