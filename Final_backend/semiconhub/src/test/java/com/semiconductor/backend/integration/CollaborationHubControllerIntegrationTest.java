package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.util.UUID;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.CollaborationHub;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Project;
import com.semiconductor.backend.repository.CollaborationHubRepository;
import com.semiconductor.backend.repository.ProjectRepository;

class CollaborationHubControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private CollaborationHubRepository
            collaborationHubRepository;

    @Autowired
    private ProjectRepository
            projectRepository;

    private Project createProject() {

        Project project =
                new Project();

        project.setProjectName(
                "Project_" + System.nanoTime());

        project.setProjectDescription(
                "Integration Test Project");

        project.setProjectStatus(
                "ACTIVE");

        return projectRepository.save(
                project);
    }

    private CollaborationHub createCollaboration() {

        Company company =
                testDataFactory.createCompany();

        Project project =
                createProject();

        CollaborationHub collaboration =
                new CollaborationHub();

        collaboration.setProject(
                project);

        collaboration.setManufacturerCompany(
                company);

        collaboration.setNdaStatus(
                "SIGNED");

        collaboration.setSecureFilePath(
                "/nda/test.pdf");

        collaboration.setCommunicationNotes(
                "Initial discussion");

        collaboration.setCollaborationStatus(
                "ACTIVE");

        return collaborationHubRepository.save(
                collaboration);
    }

    @Test
    void createCollaborationShouldPersist()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        Project project =
                createProject();

        String requestBody = """
        {
          "projectId":"%s",
          "manufacturerCompanyId":"%s",
          "ndaStatus":"SIGNED",
          "secureFilePath":"/nda/test.pdf",
          "communicationNotes":"Discussion",
          "collaborationStatus":"ACTIVE"
        }
        """.formatted(
                project.getProjectId(),
                company.getCompanyId());

        mockMvc.perform(
                post("/api/v1/collaboration-hubs")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andDo(print())
                .andExpect(
                        status().isOk());

        assertTrue(
                collaborationHubRepository.count() > 0);
    }

    @Test
    void createCollaborationShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "projectId":"%s",
          "manufacturerCompanyId":"%s",
          "ndaStatus":"SIGNED",
          "secureFilePath":"/nda/test.pdf",
          "communicationNotes":"Discussion",
          "collaborationStatus":"ACTIVE"
        }
        """.formatted(
                UUID.randomUUID(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/collaboration-hubs")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllCollaborationsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/collaboration-hubs"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getCollaborationByIdShouldReturnData()
            throws Exception {

        CollaborationHub collaboration =
                createCollaboration();

        mockMvc.perform(
                get("/api/v1/collaboration-hubs/"
                        + collaboration.getCollaborationId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getCollaborationByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/collaboration-hubs/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateCollaborationShouldReturnData()
            throws Exception {

        CollaborationHub collaboration =
                createCollaboration();

        String requestBody = """
        {
          "ndaStatus":"UPDATED",
          "secureFilePath":"/updated.pdf",
          "communicationNotes":"Updated Notes",
          "collaborationStatus":"UPDATED"
        }
        """;

        mockMvc.perform(
                put("/api/v1/collaboration-hubs/"
                        + collaboration.getCollaborationId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void deleteCollaborationShouldExecute()
            throws Exception {

        CollaborationHub collaboration =
                createCollaboration();

        mockMvc.perform(
                delete("/api/v1/collaboration-hubs/"
                        + collaboration.getCollaborationId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getCollaborationsByProjectShouldReturnData()
            throws Exception {

        CollaborationHub collaboration =
                createCollaboration();

        mockMvc.perform(
                get("/api/v1/collaboration-hubs/project/"
                        + collaboration.getProject()
                                .getProjectId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getCollaborationsByCompanyShouldReturnData()
            throws Exception {

        CollaborationHub collaboration =
                createCollaboration();

        mockMvc.perform(
                get("/api/v1/collaboration-hubs/company/"
                        + collaboration
                                .getManufacturerCompany()
                                .getCompanyId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateNdaStatusShouldReturnData()
            throws Exception {

        CollaborationHub collaboration =
                createCollaboration();

        mockMvc.perform(
                put("/api/v1/collaboration-hubs/"
                        + collaboration.getCollaborationId()
                        + "/nda")
                        .param(
                                "ndaStatus",
                                "APPROVED"))
                .andExpect(
                        status().isOk());
    }
}