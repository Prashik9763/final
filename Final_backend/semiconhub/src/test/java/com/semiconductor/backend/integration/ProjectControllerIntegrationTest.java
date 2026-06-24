package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Project;
import com.semiconductor.backend.entity.Proposal;
import com.semiconductor.backend.repository.ProjectRepository;
import com.semiconductor.backend.repository.ProposalRepository;

import org.springframework.security.test.context.support.WithMockUser;

@WithMockUser(roles = "DESIGN_HOUSE")
class ProjectControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProposalRepository proposalRepository;

    private Proposal createProposal() {

        Proposal proposal =
                new Proposal();

        proposal.setProposalTitle(
                "Proposal_" + System.nanoTime());

        proposal.setProposalDescription(
                "Integration Test Proposal");

        proposal.setProposalStatus(
                "APPROVED");

        return proposalRepository.save(
                proposal);
    }

    private Project createProject() {

        Proposal proposal =
                createProposal();

        Project project =
                new Project();

        project.setProposal(
                proposal);

        project.setProjectName(
                "Project_" + System.nanoTime());

        project.setProjectDescription(
                "Integration Project");

        project.setStartDate(
                LocalDate.now());

        project.setEndDate(
                LocalDate.now().plusMonths(6));

        project.setProjectStatus(
                "ACTIVE");

        return projectRepository.save(
                project);
    }

    @Test
    void createProjectShouldPersist()
            throws Exception {

        Proposal proposal =
                createProposal();

        String requestBody = """
        {
          "proposalId":"%s",
          "projectName":"AI Chip Project",
          "projectDescription":"New semiconductor project",
          "startDate":"2026-01-01",
          "endDate":"2026-12-31",
          "projectStatus":"ACTIVE"
        }
        """.formatted(
                proposal.getProposalId());

        mockMvc.perform(
                post("/api/v1/projects")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(
                        status().isOk());

        assertTrue(
                projectRepository.count() > 0);
    }

    @Test
    void createProjectShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "proposalId":"%s",
          "projectName":"AI Chip Project",
          "projectDescription":"New semiconductor project",
          "startDate":"2026-01-01",
          "endDate":"2026-12-31",
          "projectStatus":"ACTIVE"
        }
        """.formatted(
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/projects")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllProjectsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/projects"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getProjectByIdShouldReturnData()
            throws Exception {

        Project project =
                createProject();

        mockMvc.perform(
                get("/api/v1/projects/"
                        + project.getProjectId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getProjectByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/projects/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateProjectShouldReturnData()
            throws Exception {

        Project project =
                createProject();

        String requestBody = """
        {
          "projectName":"Updated Project",
          "projectDescription":"Updated Description",
          "startDate":"2026-01-01",
          "endDate":"2026-12-31",
          "projectStatus":"IN_PROGRESS"
        }
        """;

        mockMvc.perform(
                put("/api/v1/projects/"
                        + project.getProjectId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void deleteProjectShouldExecute()
            throws Exception {

        Project project =
                createProject();

        mockMvc.perform(
                delete("/api/v1/projects/"
                        + project.getProjectId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getProjectsPagedShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/projects/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateProjectStatusShouldReturnData()
            throws Exception {

        Project project =
                createProject();

        mockMvc.perform(
                put("/api/v1/projects/"
                        + project.getProjectId()
                        + "/status")
                        .param(
                                "status",
                                "IN_PROGRESS"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void completeProjectShouldReturnData()
            throws Exception {

        Project project =
                createProject();

        mockMvc.perform(
                put("/api/v1/projects/"
                        + project.getProjectId()
                        + "/complete"))
                .andExpect(
                        status().isOk());
    }
}