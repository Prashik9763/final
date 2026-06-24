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
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.RequirementStatus;
import com.semiconductor.backend.repository.FeasibilityAnalysisRepository;
import com.semiconductor.backend.repository.RequirementRepository;

class FeasibilityAnalysisControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private RequirementRepository requirementRepository;

    @Autowired
    private FeasibilityAnalysisRepository feasibilityRepository;

    private Requirement createRequirement() {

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
                new BigDecimal(
                        "500000"));

        requirement.setExpectedTimeline(
                "6 Months");

        requirement.setTechnicalSpecifications(
                "28nm");

        requirement.setStatus(
                RequirementStatus.SUBMITTED);

        return requirementRepository.save(
                requirement);
    }

    @Test
    void createFeasibilityAnalysisShouldCreate()
            throws Exception {

        Requirement requirement =
                createRequirement();

        User analyst =
                requirement.getCreatedBy();

        String requestBody = """
        {
          "requirementId":"%s",
          "analystId":"%s",
          "feasibilityStatus":"FEASIBLE",
          "estimatedCost":450000,
          "estimatedDurationDays":120,
          "remarks":"Looks feasible"
        }
        """.formatted(
                requirement.getRequirementId(),
                analyst.getUserId());

        mockMvc.perform(
                post("/api/v1/feasibility-analyses")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void createFeasibilityAnalysisShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "requirementId":"%s",
          "analystId":"%s",
          "feasibilityStatus":"FEASIBLE"
        }
        """.formatted(
                UUID.randomUUID(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/feasibility-analyses")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllFeasibilityAnalysesShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/feasibility-analyses"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getByIdShouldReturnData()
            throws Exception {

        Requirement requirement =
                createRequirement();

        FeasibilityAnalysis analysis =
                new FeasibilityAnalysis();

        analysis.setRequirement(
                requirement);

        analysis.setAnalyst(
                requirement.getCreatedBy());

        analysis.setFeasibilityStatus(
                "FEASIBLE");

        analysis =
                feasibilityRepository.save(
                        analysis);

        mockMvc.perform(
                get("/api/v1/feasibility-analyses/"
                        + analysis.getFeasibilityId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/feasibility-analyses/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getPagedShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/feasibility-analyses/paged")
                        .param(
                                "page",
                                "0")
                        .param(
                                "size",
                                "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateShouldUpdateData()
            throws Exception {

        Requirement requirement =
                createRequirement();

        FeasibilityAnalysis analysis =
                new FeasibilityAnalysis();

        analysis.setRequirement(
                requirement);

        analysis.setAnalyst(
                requirement.getCreatedBy());

        analysis.setFeasibilityStatus(
                "PENDING");

        analysis =
                feasibilityRepository.save(
                        analysis);

        String requestBody = """
        {
          "feasibilityStatus":"FEASIBLE",
          "estimatedCost":100000,
          "estimatedDurationDays":90,
          "remarks":"Approved"
        }
        """;

        mockMvc.perform(
                put("/api/v1/feasibility-analyses/"
                        + analysis.getFeasibilityId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        FeasibilityAnalysis updated =
                feasibilityRepository.findById(
                        analysis.getFeasibilityId())
                        .orElseThrow();

        assertEquals(
                "FEASIBLE",
                updated.getFeasibilityStatus());
    }

    @Test
    void deleteShouldDeleteRecord()
            throws Exception {

        Requirement requirement =
                createRequirement();

        FeasibilityAnalysis analysis =
                new FeasibilityAnalysis();

        analysis.setRequirement(
                requirement);

        analysis.setAnalyst(
                requirement.getCreatedBy());

        analysis.setFeasibilityStatus(
                "FEASIBLE");

        analysis =
                feasibilityRepository.save(
                        analysis);

        mockMvc.perform(
                delete("/api/v1/feasibility-analyses/"
                        + analysis.getFeasibilityId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getByRequirementIdShouldReturnData()
            throws Exception {

        Requirement requirement =
                createRequirement();

        FeasibilityAnalysis analysis =
                new FeasibilityAnalysis();

        analysis.setRequirement(
                requirement);

        analysis.setAnalyst(
                requirement.getCreatedBy());

        analysis.setFeasibilityStatus(
                "FEASIBLE");

        feasibilityRepository.save(
                analysis);

        mockMvc.perform(
                get("/api/v1/feasibility-analyses/requirement/"
                        + requirement.getRequirementId()))
                .andExpect(
                        status().isOk());
    }
}