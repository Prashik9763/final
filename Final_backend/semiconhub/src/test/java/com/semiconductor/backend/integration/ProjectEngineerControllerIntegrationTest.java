package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Project;
import com.semiconductor.backend.entity.ProjectEngineer;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.ProjectEngineerRepository;
import com.semiconductor.backend.repository.ProjectRepository;

class ProjectEngineerControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private ProjectEngineerRepository
            projectEngineerRepository;

    @Autowired
    private ProjectRepository
            projectRepository;

    private User createEngineer() {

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

    private Project createProject() {

        Project project =
                new Project();

        project.setProjectName(
                "PROJECT_" + System.nanoTime());

        project.setProjectDescription(
                "Integration Test Project");

        project.setProjectStatus(
                "ACTIVE");

        return projectRepository.save(
                project);
    }

    private ProjectEngineer createProjectEngineer() {

        Project project =
                createProject();

        User engineer =
                createEngineer();

        ProjectEngineer entity =
                new ProjectEngineer();

        entity.setProject(
                project);

        entity.setEngineer(
                engineer);

        entity.setAssignedRole(
                "DESIGN_ENGINEER");

        entity.setAllocationPercentage(
                100);

        return projectEngineerRepository.save(
                entity);
    }

    @Test
    void createProjectEngineerShouldPersist()
            throws Exception {

        Project project =
                createProject();

        User engineer =
                createEngineer();

        String requestBody = """
        {
          "projectId":"%s",
          "engineerId":"%s",
          "assignedRole":"DESIGN_ENGINEER",
          "allocationPercentage":100
        }
        """.formatted(
                project.getProjectId(),
                engineer.getUserId());

        mockMvc.perform(
                post("/api/v1/project-engineers")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isCreated());

        assertTrue(
                projectEngineerRepository.count() > 0);
    }

    @Test
    void createProjectEngineerShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "projectId":"%s",
          "engineerId":"%s",
          "assignedRole":"DESIGN_ENGINEER",
          "allocationPercentage":100
        }
        """.formatted(
                UUID.randomUUID(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/project-engineers")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllProjectEngineersShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/project-engineers"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getProjectEngineerByIdShouldReturnData()
            throws Exception {

        ProjectEngineer entity =
                createProjectEngineer();

        mockMvc.perform(
                get("/api/v1/project-engineers/"
                        + entity.getProjectEngineerId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getProjectEngineerByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/project-engineers/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateProjectEngineerShouldReturnData()
            throws Exception {

        ProjectEngineer entity =
                createProjectEngineer();

        String requestBody = """
        {
          "assignedRole":"LEAD_ENGINEER",
          "allocationPercentage":75
        }
        """;

        mockMvc.perform(
                put("/api/v1/project-engineers/"
                        + entity.getProjectEngineerId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void deleteProjectEngineerShouldExecute()
            throws Exception {

        ProjectEngineer entity =
                createProjectEngineer();

        mockMvc.perform(
                delete("/api/v1/project-engineers/"
                        + entity.getProjectEngineerId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getProjectEngineersPagedShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/project-engineers/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getProjectEngineersByProjectIdShouldReturnData()
            throws Exception {

        ProjectEngineer entity =
                createProjectEngineer();

        mockMvc.perform(
                get("/api/v1/project-engineers/project/"
                        + entity.getProject()
                                .getProjectId()))
                .andExpect(
                        status().isOk());
    }
}