package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import com.semiconductor.backend.enums.CompanyStatus;
import com.semiconductor.backend.repository.CompanyRepository;

class CompanyControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private CompanyRepository companyRepository;

    private String createCompanyRequest() {
    	
    	long id = System.nanoTime();
    	
        return """
        {
          "companyName":"Test Company",
          "companyType":"MANUFACTURER",
          "industry":"Semiconductor",
          "gstNumber":"GST123456",
          "email":"company@test.com",
          "contactNumber":"9876543210",
          "address":"Ahmedabad",
          "country":"India"
        }
        """.formatted(id, id);
    }

    @Test
    void createCompanyShouldPersistCompany()
            throws Exception {

        mockMvc.perform(
                post("/api/v1/companies")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                createCompanyRequest()))
                .andExpect(status().isOk());

        assertTrue(
                companyRepository.existsByEmail(
                        "company@test.com"));
    }

    @Test
    void createCompanyShouldFailWhenEmailExists()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        String request = """
        {
          "companyName":"Duplicate",
          "companyType":"MANUFACTURER",
          "industry":"Semiconductor",
          "gstNumber":"GST999999",
          "email":"EMAIL_PLACEHOLDER",
          "contactNumber":"9999999999",
          "address":"Ahmedabad",
          "country":"India"
        }
        """
        .replace(
                "EMAIL_PLACEHOLDER",
                company.getEmail());

        mockMvc.perform(
                post("/api/v1/companies")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createCompanyShouldFailWhenGstExists()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        String request = """
        {
          "companyName":"Duplicate GST",
          "companyType":"MANUFACTURER",
          "industry":"Semiconductor",
          "gstNumber":"GST_PLACEHOLDER",
          "email":"new@test.com",
          "contactNumber":"9999999999",
          "address":"Ahmedabad",
          "country":"India"
        }
        """
        .replace(
                "GST_PLACEHOLDER",
                company.getGstNumber());

        mockMvc.perform(
                post("/api/v1/companies")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createCompanyShouldFailWhenNameMissing()
            throws Exception {

        String request = """
        {
          "companyType":"MANUFACTURER"
        }
        """;

        mockMvc.perform(
                post("/api/v1/companies")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllCompaniesShouldReturnSuccess()
            throws Exception {

        testDataFactory.createCompany();

        mockMvc.perform(
                get("/api/v1/companies"))
                .andExpect(status().isOk());
    }

    @Test
    void getCompanyByIdShouldReturnCompany()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        mockMvc.perform(
                get("/api/v1/companies/"
                        + company.getCompanyId()))
                .andExpect(status().isOk());
    }

    @Test
    void getCompanyByIdShouldFailWhenNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/companies/"
                        + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void getCompaniesPagedShouldReturnSuccess()
            throws Exception {

        testDataFactory.createCompany();

        mockMvc.perform(
                get("/api/v1/companies/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void searchCompaniesShouldReturnSuccess()
            throws Exception {

        testDataFactory.createCompany();

        mockMvc.perform(
                get("/api/v1/companies/search")
                        .param("keyword", "Test"))
                .andExpect(status().isOk());
    }

    @Test
    void searchCompaniesShouldReturnEmptyResult()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/companies/search")
                        .param(
                                "keyword",
                                "XYZ_NOT_FOUND"))
                .andExpect(status().isOk());
    }

    @Test
    void getCompaniesByTypeShouldReturnSuccess()
            throws Exception {

        testDataFactory.createCompany();

        mockMvc.perform(
                get("/api/v1/companies/filter/type")
                        .param(
                                "companyType",
                                "MANUFACTURER"))
                .andExpect(status().isOk());
    }

    @Test
    void getCompaniesByStatusShouldReturnSuccess()
            throws Exception {

        testDataFactory.createCompany();

        mockMvc.perform(
                get("/api/v1/companies/filter/status")
                        .param(
                                "status",
                                "ACTIVE"))
                .andExpect(status().isOk());
    }

    @Test
    void updateCompanyShouldUpdateData()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        String request = """
        {
          "companyName":"Updated Company"
        }
        """;

        mockMvc.perform(
                put("/api/v1/companies/"
                        + company.getCompanyId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk());

        Company updated =
                companyRepository.findById(
                        company.getCompanyId())
                        .orElseThrow();

        assertEquals(
                "Updated Company",
                updated.getCompanyName());
    }

    @Test
    void updateCompanyShouldFailWhenNotFound()
            throws Exception {

        String request = """
        {
          "companyName":"Updated Company"
        }
        """;

        mockMvc.perform(
                put("/api/v1/companies/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteCompanyShouldMarkInactive()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        mockMvc.perform(
                delete("/api/v1/companies/"
                        + company.getCompanyId()))
                .andExpect(status().isOk());

        Company deleted =
                companyRepository.findById(
                        company.getCompanyId())
                        .orElseThrow();

        assertEquals(
                CompanyStatus.INACTIVE,
                deleted.getStatus());
    }

    @Test
    void deleteCompanyShouldFailWhenNotFound()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/companies/"
                        + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}