package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.RequirementStatus;
import com.semiconductor.backend.repository.RequirementRepository;

import org.springframework.security.test.context.support.WithMockUser;

@WithMockUser(roles = "BUYER")
class RequirementControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private RequirementRepository requirementRepository;

    private User createBuyerUser() {

        Company company =
                testDataFactory.createCompany();

        Role role =
                testDataFactory.createRole();

        Department department =
                testDataFactory.createDepartment(
                        company);

        return testDataFactory.createUser(
                company,
                role,
                department);
    }

    @Test
    void createRequirementShouldPersistRequirement()
            throws Exception {

        User user =
                createBuyerUser();

        String requestBody = """
        {
          "buyerCompanyId":"%s",
          "createdBy":"%s",
          "title":"Custom ASIC Development",
          "requirementType":"ASIC",
          "chipCategory":"AUTOMOTIVE",
          "quantity":1000,
          "budget":500000,
          "expectedTimeline":"6 Months",
          "technicalSpecifications":"28nm ASIC"
        }
        """.formatted(
                user.getCompany().getCompanyId(),
                user.getUserId());

        mockMvc.perform(
                post("/api/v1/requirements")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        assertTrue(
                requirementRepository.count() > 0);
    }

    @Test
    void createRequirementShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "buyerCompanyId":"%s",
          "createdBy":"%s",
          "title":"ASIC"
        }
        """.formatted(
                UUID.randomUUID(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/requirements")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllRequirementsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/requirements"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getRequirementsPagedShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/requirements/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getRequirementByIdShouldReturnRequirement()
            throws Exception {

        User user =
                createBuyerUser();

        Requirement requirement =
                new Requirement();

        requirement.setBuyerCompany(
                user.getCompany());

        requirement.setCreatedBy(
                user);

        requirement.setTitle(
                "Test Requirement");

        requirement.setStatus(
                RequirementStatus.SUBMITTED);

        requirement =
                requirementRepository.save(
                        requirement);

        mockMvc.perform(
                get("/api/v1/requirements/"
                        + requirement.getRequirementId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getRequirementByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/requirements/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateRequirementShouldUpdateData()
            throws Exception {

        User user =
                createBuyerUser();

        Requirement requirement =
                new Requirement();

        requirement.setBuyerCompany(
                user.getCompany());

        requirement.setCreatedBy(
                user);

        requirement.setTitle(
                "Old Requirement");

        requirement.setStatus(
                RequirementStatus.SUBMITTED);

        requirement =
                requirementRepository.save(
                        requirement);

        String requestBody = """
        {
          "title":"Updated Requirement"
        }
        """;

        mockMvc.perform(
                put("/api/v1/requirements/"
                        + requirement.getRequirementId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        Requirement updated =
                requirementRepository.findById(
                        requirement.getRequirementId())
                        .orElseThrow();

        assertEquals(
                "Updated Requirement",
                updated.getTitle());
    }

    @Test
    void deleteRequirementShouldMarkCancelled()
            throws Exception {

        User user =
                createBuyerUser();

        Requirement requirement =
                new Requirement();

        requirement.setBuyerCompany(
                user.getCompany());

        requirement.setCreatedBy(
                user);

        requirement.setTitle(
                "Delete Requirement");

        requirement.setStatus(
                RequirementStatus.SUBMITTED);

        requirement =
                requirementRepository.save(
                        requirement);

        mockMvc.perform(
                delete("/api/v1/requirements/"
                        + requirement.getRequirementId()))
                .andExpect(
                        status().isOk());

        Requirement deleted =
                requirementRepository.findById(
                        requirement.getRequirementId())
                        .orElseThrow();

        assertEquals(
                RequirementStatus.CANCELLED,
                deleted.getStatus());
    }

    @Test
    void saveDraftRequirementShouldCreateDraft()
            throws Exception {

        User user =
                createBuyerUser();

        String requestBody = """
        {
          "buyerCompanyId":"%s",
          "createdBy":"%s",
          "title":"Draft Requirement"
        }
        """.formatted(
                user.getCompany().getCompanyId(),
                user.getUserId());

        mockMvc.perform(
                post("/api/v1/requirements/draft")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void submitRequirementShouldChangeStatus()
            throws Exception {

        User user =
                createBuyerUser();

        Requirement requirement =
                new Requirement();

        requirement.setBuyerCompany(
                user.getCompany());

        requirement.setCreatedBy(
                user);

        requirement.setTitle(
                "Draft Requirement");

        requirement.setStatus(
                RequirementStatus.DRAFT);

        requirement =
                requirementRepository.save(
                        requirement);

        mockMvc.perform(
                put("/api/v1/requirements/"
                        + requirement.getRequirementId()
                        + "/submit"))
                .andExpect(
                        status().isOk());

        Requirement updated =
                requirementRepository.findById(
                        requirement.getRequirementId())
                        .orElseThrow();

        assertEquals(
                RequirementStatus.SUBMITTED,
                updated.getStatus());
    }

    @Test
    void getRequirementsByCompanyShouldReturnData()
            throws Exception {

        User user =
                createBuyerUser();

        mockMvc.perform(
                get("/api/v1/requirements/company/"
                        + user.getCompany().getCompanyId())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }
}