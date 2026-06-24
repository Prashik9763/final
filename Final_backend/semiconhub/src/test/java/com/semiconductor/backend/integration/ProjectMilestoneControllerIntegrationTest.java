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
import com.semiconductor.backend.entity.ProjectMilestone;
import com.semiconductor.backend.repository.ProjectMilestoneRepository;
import com.semiconductor.backend.repository.ProjectRepository;

import org.springframework.security.test.context.support.WithMockUser;

@WithMockUser(roles = "DESIGN_HOUSE")
class ProjectMilestoneControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private ProjectMilestoneRepository
            projectMilestoneRepository;

    @Autowired
    private ProjectRepository
            projectRepository;

    private Project createProject() {

        Project project =
                new Project();

        project.setProjectName(
                "PROJECT_" + System.nanoTime());

        project.setProjectDescription(
                "Integration Test Project");

        project.setStartDate(
                LocalDate.now());

        project.setEndDate(
                LocalDate.now().plusMonths(6));

        project.setProjectStatus(
                "ACTIVE");

        return projectRepository.save(
                project);
    }

    private ProjectMilestone createMilestone() {

        Project project =
                createProject();

        ProjectMilestone milestone =
                new ProjectMilestone();

        milestone.setProject(
                project);

        milestone.setMilestoneName(
                "MILESTONE_" + System.nanoTime());

        milestone.setMilestoneDescription(
                "Integration Test Milestone");

        milestone.setTargetDate(
                LocalDate.now().plusDays(30));

        milestone.setMilestoneStatus(
                "PENDING");

        return projectMilestoneRepository.save(
                milestone);
    }

    @Test
    void createProjectMilestoneShouldPersist()
            throws Exception {

        Project project =
                createProject();

        String requestBody = """
        {
          "projectId":"%s",
          "milestoneName":"Design Phase",
          "milestoneDescription":"Initial Design",
          "targetDate":"2026-12-31",
          "milestoneStatus":"PENDING"
        }
        """.formatted(
                project.getProjectId());

        mockMvc.perform(
                post("/api/v1/project-milestones")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        assertTrue(
                projectMilestoneRepository.count() > 0);
    }

    @Test
    void createProjectMilestoneShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "projectId":"%s",
          "milestoneName":"Design Phase",
          "milestoneDescription":"Initial Design",
          "targetDate":"2026-12-31",
          "milestoneStatus":"PENDING"
        }
        """.formatted(
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/project-milestones")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllProjectMilestonesShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/project-milestones"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getProjectMilestoneByIdShouldReturnData()
            throws Exception {

        ProjectMilestone milestone =
                createMilestone();

        mockMvc.perform(
                get("/api/v1/project-milestones/"
                        + milestone.getMilestoneId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getProjectMilestoneByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/project-milestones/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateProjectMilestoneShouldReturnData()
            throws Exception {

        ProjectMilestone milestone =
                createMilestone();

        String requestBody = """
        {
          "milestoneName":"Updated Milestone",
          "milestoneDescription":"Updated Description",
          "targetDate":"2027-01-01",
          "milestoneStatus":"IN_PROGRESS"
        }
        """;

        mockMvc.perform(
                put("/api/v1/project-milestones/"
                        + milestone.getMilestoneId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void deleteProjectMilestoneShouldExecute()
            throws Exception {

        ProjectMilestone milestone =
                createMilestone();

        mockMvc.perform(
                delete("/api/v1/project-milestones/"
                        + milestone.getMilestoneId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getProjectMilestonesPagedShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/project-milestones/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void startProjectMilestoneShouldReturnData()
            throws Exception {

        ProjectMilestone milestone =
                createMilestone();

        mockMvc.perform(
                put("/api/v1/project-milestones/"
                        + milestone.getMilestoneId()
                        + "/start"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void completeProjectMilestoneShouldReturnData()
            throws Exception {

        ProjectMilestone milestone =
                createMilestone();

        mockMvc.perform(
                put("/api/v1/project-milestones/"
                        + milestone.getMilestoneId()
                        + "/complete"))
                .andExpect(
                        status().isOk());
    }
}