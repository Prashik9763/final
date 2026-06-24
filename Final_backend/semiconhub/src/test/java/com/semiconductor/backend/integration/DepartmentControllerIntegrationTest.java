package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.DepartmentRepository;

class DepartmentControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    void createDepartmentShouldPersistDepartment()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        String request = """
        {
            "departmentName":"Engineering",
            "description":"Engineering Department",
            "companyId":"%s"
        }
        """.formatted(
                company.getCompanyId());

        mockMvc.perform(
                post("/api/v1/departments")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(
                        status().isOk());
    }

    @Test
    void createDepartmentShouldFailWhenCompanyNotFound()
            throws Exception {

        String request = """
        {
            "departmentName":"Engineering",
            "description":"Engineering Department",
            "companyId":"%s"
        }
        """.formatted(
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/departments")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void createDepartmentShouldFailWhenDuplicateNameExists()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        Department department =
                new Department();

        department.setDepartmentName(
                "Engineering");

        department.setDescription(
                "Existing Department");

        department.setCompany(
                company);

        department.setStatus(
                Status.ACTIVE);

        departmentRepository.save(
                department);

        String request = """
        {
            "departmentName":"Engineering",
            "description":"Duplicate Department",
            "companyId":"%s"
        }
        """.formatted(
                company.getCompanyId());

        mockMvc.perform(
                post("/api/v1/departments")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(
                        status().isBadRequest());
    }

    @Test
    void getAllDepartmentsShouldExecute()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        testDataFactory.createDepartment(
                company);

        mockMvc.perform(
                get("/api/v1/departments"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getDepartmentByIdShouldExecute()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        Department department =
                testDataFactory.createDepartment(
                        company);

        mockMvc.perform(
                get("/api/v1/departments/"
                        + department.getDepartmentId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getDepartmentByIdShouldFailWhenNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/departments/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateDepartmentShouldExecute()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        Department department =
                testDataFactory.createDepartment(
                        company);

        String request = """
        {
            "departmentName":"Updated Department",
            "description":"Updated Description"
        }
        """;

        mockMvc.perform(
                put("/api/v1/departments/"
                        + department.getDepartmentId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(
                        status().isOk());

        Department updated =
                departmentRepository.findById(
                        department.getDepartmentId())
                        .orElseThrow();

        assertEquals(
                "Updated Department",
                updated.getDepartmentName());
    }

    @Test
    void updateDepartmentShouldFailWhenNotFound()
            throws Exception {

        String request = """
        {
            "departmentName":"Updated Department",
            "description":"Updated Description"
        }
        """;

        mockMvc.perform(
                put("/api/v1/departments/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void deleteDepartmentShouldMarkInactive()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        Department department =
                testDataFactory.createDepartment(
                        company);

        mockMvc.perform(
                delete("/api/v1/departments/"
                        + department.getDepartmentId()))
                .andExpect(
                        status().isOk());

        Department deleted =
                departmentRepository.findById(
                        department.getDepartmentId())
                        .orElseThrow();

        assertEquals(
                Status.INACTIVE,
                deleted.getStatus());
    }

    @Test
    void deleteDepartmentShouldFailWhenNotFound()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/departments/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getDepartmentsPagedShouldExecute()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        testDataFactory.createDepartment(
                company);

        mockMvc.perform(
                get("/api/v1/departments/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getDepartmentsByCompanyShouldExecute()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        testDataFactory.createDepartment(
                company);

        mockMvc.perform(
                get("/api/v1/departments/company/"
                        + company.getCompanyId())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(
                        status().isOk());
    }
}