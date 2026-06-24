package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Document;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.DocumentRepository;

class DocumentControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private DocumentRepository documentRepository;

    private User createUser() {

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

    private Document createDocument() {

        User user =
                createUser();

        Document document =
                new Document();

        document.setUploadedBy(
                user);

        document.setEntityType(
                "RFQ");

        document.setEntityId(
                UUID.randomUUID());

        document.setDocumentName(
                "test-document.pdf");

        document.setFilePath(
                "/documents/test-document.pdf");

        return documentRepository.save(
                document);
    }

    @Test
    void createDocumentShouldPersist()
            throws Exception {

        User user =
                createUser();

        String requestBody = """
        {
          "uploadedBy":"%s",
          "entityType":"RFQ",
          "entityId":"%s",
          "documentName":"quotation.pdf",
          "filePath":"/documents/quotation.pdf"
        }
        """.formatted(
                user.getUserId(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/documents")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isOk());

        assertTrue(
                documentRepository.count() > 0);
    }

    @Test
    void createDocumentShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "uploadedBy":"%s",
          "entityType":"RFQ",
          "entityId":"%s",
          "documentName":"quotation.pdf",
          "filePath":"/documents/quotation.pdf"
        }
        """.formatted(
                UUID.randomUUID(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/documents")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllDocumentsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/documents"))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void getDocumentByIdShouldReturnData()
            throws Exception {

        Document document =
                createDocument();

        mockMvc.perform(
                get("/api/v1/documents/"
                        + document.getDocumentId()))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void getDocumentByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/documents/"
                        + UUID.randomUUID()))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateDocumentShouldReturnData()
            throws Exception {

        Document document =
                createDocument();

        String requestBody = """
        {
          "documentName":"updated-file.pdf",
          "filePath":"/documents/updated-file.pdf"
        }
        """;

        mockMvc.perform(
                put("/api/v1/documents/"
                        + document.getDocumentId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateDocumentShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "documentName":"updated-file.pdf",
          "filePath":"/documents/updated-file.pdf"
        }
        """;

        mockMvc.perform(
                put("/api/v1/documents/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void deleteDocumentShouldExecute()
            throws Exception {

        Document document =
                createDocument();

        mockMvc.perform(
                delete("/api/v1/documents/"
                        + document.getDocumentId()))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }
}