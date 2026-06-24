package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.FeasibilityAnalysis;
import com.semiconductor.backend.entity.Proposal;
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.RequirementStatus;
import com.semiconductor.backend.repository.FeasibilityAnalysisRepository;
import com.semiconductor.backend.repository.ProposalRepository;
import com.semiconductor.backend.repository.RequirementRepository;

import org.springframework.security.test.context.support.WithMockUser;

@WithMockUser(roles = "DESIGN_HOUSE")
class ProposalControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private RequirementRepository requirementRepository;

    @Autowired
    private FeasibilityAnalysisRepository feasibilityRepository;

    @Autowired
    private ProposalRepository proposalRepository;

    private FeasibilityAnalysis createFeasibilityAnalysis() {

        Company company =
                testDataFactory.createCompany();

        Role role =
                testDataFactory.createRole();

        Department department =
                testDataFactory.createDepartment(
                        company);

        User user =
                testDataFactory.createUser(
                        company,
                        role,
                        department);

        Requirement requirement =
                new Requirement();

        requirement.setBuyerCompany(
                company);

        requirement.setCreatedBy(
                user);

        requirement.setTitle(
                "ASIC Design");

        requirement.setRequirementType(
                "ASIC");

        requirement.setChipCategory(
                "AUTOMOTIVE");

        requirement.setQuantity(
                1000);

        requirement.setBudget(
                new BigDecimal("500000"));

        requirement.setExpectedTimeline(
                "6 Months");

        requirement.setTechnicalSpecifications(
                "28nm");

        requirement.setStatus(
                RequirementStatus.SUBMITTED);

        requirement =
                requirementRepository.save(
                        requirement);

        FeasibilityAnalysis analysis =
                new FeasibilityAnalysis();

        analysis.setRequirement(
                requirement);

        analysis.setAnalyst(
                user);

        analysis.setFeasibilityStatus(
                "FEASIBLE");

        analysis.setEstimatedCost(
                new BigDecimal("450000"));

        analysis.setEstimatedDurationDays(
                120);

        analysis.setRemarks(
                "Feasible");

        return feasibilityRepository.save(
                analysis);
    }

    @Test
    void createProposalShouldPersistProposal()
            throws Exception {

        FeasibilityAnalysis analysis =
                createFeasibilityAnalysis();

        User designer =
                analysis.getAnalyst();

        String requestBody = """
        {
          "feasibilityId":"%s",
          "designerId":"%s",
          "proposalTitle":"Test Proposal",
          "proposalDescription":"Test Description",
          "estimatedBudget":50000,
          "proposalStatus":"DRAFT"
        }
        """.formatted(
                analysis.getFeasibilityId(),
                designer.getUserId());

        mockMvc.perform(
                post("/api/v1/proposals")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void createProposalShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "feasibilityId":"%s",
          "designerId":"%s",
          "proposalTitle":"Test Proposal",
          "proposalDescription":"Test Description",
          "estimatedBudget":50000,
          "proposalStatus":"DRAFT"
        }
        """.formatted(
                UUID.randomUUID(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/proposals")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllProposalsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/proposals"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getProposalsPagedShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/proposals/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getProposalByIdShouldReturnProposal()
            throws Exception {

        FeasibilityAnalysis analysis =
                createFeasibilityAnalysis();

        Proposal proposal =
                new Proposal();

        proposal.setFeasibilityAnalysis(
                analysis);

        proposal.setDesigner(
                analysis.getAnalyst());

        proposal.setProposalTitle(
                "Test Proposal");

        proposal.setProposalDescription(
                "Description");

        proposal.setEstimatedBudget(
                new BigDecimal("10000"));

        proposal.setProposalStatus(
                "DRAFT");

        proposal =
                proposalRepository.save(
                        proposal);

        mockMvc.perform(
                get("/api/v1/proposals/"
                        + proposal.getProposalId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getProposalByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/proposals/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateProposalShouldUpdateData()
            throws Exception {

        FeasibilityAnalysis analysis =
                createFeasibilityAnalysis();

        Proposal proposal =
                new Proposal();

        proposal.setFeasibilityAnalysis(
                analysis);

        proposal.setDesigner(
                analysis.getAnalyst());

        proposal.setProposalTitle(
                "Old Proposal");

        proposal.setProposalStatus(
                "DRAFT");

        proposal =
                proposalRepository.save(
                        proposal);

        String requestBody = """
        {
          "proposalTitle":"Updated Proposal",
          "proposalDescription":"Updated Description",
          "estimatedBudget":75000,
          "proposalStatus":"APPROVED"
        }
        """;

        mockMvc.perform(
                put("/api/v1/proposals/"
                        + proposal.getProposalId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        Proposal updated =
                proposalRepository.findById(
                        proposal.getProposalId())
                        .orElseThrow();

        assertEquals(
                "Updated Proposal",
                updated.getProposalTitle());

        assertEquals(
                "APPROVED",
                updated.getProposalStatus());
    }

    @Test
    void deleteProposalShouldDeleteRecord()
            throws Exception {

        FeasibilityAnalysis analysis =
                createFeasibilityAnalysis();

        Proposal proposal =
                new Proposal();

        proposal.setFeasibilityAnalysis(
                analysis);

        proposal.setDesigner(
                analysis.getAnalyst());

        proposal.setProposalTitle(
                "Delete Proposal");

        proposal.setProposalStatus(
                "DRAFT");

        proposal =
                proposalRepository.save(
                        proposal);

        mockMvc.perform(
                delete("/api/v1/proposals/"
                        + proposal.getProposalId()))
                .andExpect(
                        status().isOk());
    }
}