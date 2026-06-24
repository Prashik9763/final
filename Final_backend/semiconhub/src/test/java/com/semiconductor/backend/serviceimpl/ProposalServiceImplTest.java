package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateProposalRequestDto;
import com.semiconductor.backend.dto.request.UpdateProposalRequestDto;
import com.semiconductor.backend.dto.response.ProposalResponseDto;
import com.semiconductor.backend.entity.FeasibilityAnalysis;
import com.semiconductor.backend.entity.Proposal;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.FeasibilityAnalysisRepository;
import com.semiconductor.backend.repository.ProposalRepository;
import com.semiconductor.backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class ProposalServiceImplTest {

    @Mock
    private ProposalRepository proposalRepository;

    @Mock
    private FeasibilityAnalysisRepository feasibilityRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProposalServiceImpl service;

    @Test
    void createProposal_ShouldReturnResponse() {

        UUID feasibilityId = UUID.randomUUID();
        UUID designerId = UUID.randomUUID();

        CreateProposalRequestDto request =
                new CreateProposalRequestDto();

        request.setFeasibilityId(feasibilityId);
        request.setDesignerId(designerId);
        request.setProposalTitle("AI Proposal");

        FeasibilityAnalysis feasibility =
                new FeasibilityAnalysis();

        feasibility.setFeasibilityId(feasibilityId);

        User designer = new User();
        designer.setUserId(designerId);
        designer.setFullName("John Doe");

        Proposal proposal = new Proposal();

        proposal.setProposalId(UUID.randomUUID());
        proposal.setFeasibilityAnalysis(feasibility);
        proposal.setDesigner(designer);
        proposal.setProposalTitle("AI Proposal");

        when(feasibilityRepository.findById(feasibilityId))
                .thenReturn(Optional.of(feasibility));

        when(userRepository.findById(designerId))
                .thenReturn(Optional.of(designer));

        when(proposalRepository.save(any(Proposal.class)))
                .thenReturn(proposal);

        ProposalResponseDto response =
                service.createProposal(request);

        assertNotNull(response);
        assertEquals(
                "AI Proposal",
                response.getProposalTitle());
    }

    @Test
    void createProposal_WhenFeasibilityNotFound_ShouldThrowException() {

        UUID feasibilityId = UUID.randomUUID();

        CreateProposalRequestDto request =
                new CreateProposalRequestDto();

        request.setFeasibilityId(feasibilityId);

        when(feasibilityRepository.findById(feasibilityId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createProposal(request));
    }

    @Test
    void createProposal_WhenDesignerNotFound_ShouldThrowException() {

        UUID feasibilityId = UUID.randomUUID();
        UUID designerId = UUID.randomUUID();

        FeasibilityAnalysis feasibility =
                new FeasibilityAnalysis();

        feasibility.setFeasibilityId(feasibilityId);

        CreateProposalRequestDto request =
                new CreateProposalRequestDto();

        request.setFeasibilityId(feasibilityId);
        request.setDesignerId(designerId);

        when(feasibilityRepository.findById(feasibilityId))
                .thenReturn(Optional.of(feasibility));

        when(userRepository.findById(designerId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createProposal(request));
    }

    @Test
    void getProposalById_ShouldReturnResponse() {

        UUID proposalId = UUID.randomUUID();

        FeasibilityAnalysis feasibility =
                new FeasibilityAnalysis();

        feasibility.setFeasibilityId(UUID.randomUUID());

        User designer = new User();
        designer.setUserId(UUID.randomUUID());
        designer.setFullName("John Doe");

        Proposal proposal = new Proposal();

        proposal.setProposalId(proposalId);
        proposal.setFeasibilityAnalysis(feasibility);
        proposal.setDesigner(designer);

        when(proposalRepository.findById(proposalId))
                .thenReturn(Optional.of(proposal));

        ProposalResponseDto response =
                service.getProposalById(proposalId);

        assertEquals(
                proposalId,
                response.getProposalId());
    }

    @Test
    void getProposalById_WhenNotFound_ShouldThrowException() {

        UUID proposalId = UUID.randomUUID();

        when(proposalRepository.findById(proposalId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getProposalById(proposalId));
    }

    @Test
    void updateProposal_ShouldUpdateFields() {

        UUID proposalId = UUID.randomUUID();

        FeasibilityAnalysis feasibility =
                new FeasibilityAnalysis();

        feasibility.setFeasibilityId(UUID.randomUUID());

        User designer = new User();
        designer.setUserId(UUID.randomUUID());
        designer.setFullName("John Doe");

        Proposal proposal = new Proposal();

        proposal.setProposalId(proposalId);
        proposal.setFeasibilityAnalysis(feasibility);
        proposal.setDesigner(designer);

        UpdateProposalRequestDto request =
                new UpdateProposalRequestDto();

        request.setProposalTitle("Updated Proposal");
        request.setEstimatedBudget(
                BigDecimal.valueOf(100000));

        when(proposalRepository.findById(proposalId))
                .thenReturn(Optional.of(proposal));

        when(proposalRepository.save(any(Proposal.class)))
                .thenReturn(proposal);

        ProposalResponseDto response =
                service.updateProposal(
                        proposalId,
                        request);

        assertEquals(
                "Updated Proposal",
                response.getProposalTitle());

        assertEquals(
                BigDecimal.valueOf(100000),
                response.getEstimatedBudget());
    }

    @Test
    void deleteProposal_ShouldCallRepository() {

        UUID proposalId = UUID.randomUUID();

        when(proposalRepository.existsById(proposalId))
                .thenReturn(true);

        service.deleteProposal(proposalId);

        verify(proposalRepository)
                .deleteById(proposalId);
    }

    @Test
    void deleteProposal_WhenNotFound_ShouldThrowException() {

        UUID proposalId = UUID.randomUUID();

        when(proposalRepository.existsById(proposalId))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteProposal(proposalId));
    }

    @Test
    void getAllProposals_ShouldReturnList() {

        FeasibilityAnalysis feasibility =
                new FeasibilityAnalysis();

        feasibility.setFeasibilityId(UUID.randomUUID());

        User designer = new User();
        designer.setUserId(UUID.randomUUID());
        designer.setFullName("John Doe");

        Proposal proposal = new Proposal();

        proposal.setProposalId(UUID.randomUUID());
        proposal.setFeasibilityAnalysis(feasibility);
        proposal.setDesigner(designer);

        when(proposalRepository.findAll())
                .thenReturn(List.of(proposal));

        List<ProposalResponseDto> responses =
                service.getAllProposals();

        assertEquals(1, responses.size());
    }

    @Test
    void approveProposal_ShouldUpdateStatus() {

        UUID proposalId = UUID.randomUUID();

        FeasibilityAnalysis feasibility =
                new FeasibilityAnalysis();
        feasibility.setFeasibilityId(UUID.randomUUID());

        User designer = new User();
        designer.setUserId(UUID.randomUUID());
        designer.setFullName("John Doe");

        Proposal proposal = new Proposal();
        proposal.setProposalId(proposalId);
        proposal.setFeasibilityAnalysis(feasibility);
        proposal.setDesigner(designer);

        when(proposalRepository.findById(proposalId))
                .thenReturn(Optional.of(proposal));

        when(proposalRepository.save(any(Proposal.class)))
                .thenReturn(proposal);

        ProposalResponseDto response =
                service.approveProposal(proposalId);

        assertEquals(
                "APPROVED",
                response.getProposalStatus());
    }

    @Test
    void rejectProposal_ShouldUpdateStatus() {

        UUID proposalId = UUID.randomUUID();

        FeasibilityAnalysis feasibility =
                new FeasibilityAnalysis();
        feasibility.setFeasibilityId(UUID.randomUUID());

        User designer = new User();
        designer.setUserId(UUID.randomUUID());
        designer.setFullName("John Doe");

        Proposal proposal = new Proposal();
        proposal.setProposalId(proposalId);
        proposal.setFeasibilityAnalysis(feasibility);
        proposal.setDesigner(designer);

        when(proposalRepository.findById(proposalId))
                .thenReturn(Optional.of(proposal));

        when(proposalRepository.save(any(Proposal.class)))
                .thenReturn(proposal);

        ProposalResponseDto response =
                service.rejectProposal(proposalId);

        assertEquals(
                "REJECTED",
                response.getProposalStatus());
    }
}