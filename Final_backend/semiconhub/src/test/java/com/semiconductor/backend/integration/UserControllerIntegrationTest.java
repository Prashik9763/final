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
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.UserStatus;
import com.semiconductor.backend.repository.UserRepository;

class UserControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void createUserShouldPersistUser()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        Role role =
                testDataFactory.createRole();

        Department department =
                testDataFactory.createDepartment(
                        company);

        String email =
                "user"
                        + System.nanoTime()
                        + "@test.com";

        String requestBody = """
        {
            "companyId":"%s",
            "roleId":"%s",
            "departmentId":"%s",
            "fullName":"Test User",
            "email":"%s",
            "password":"Password123",
            "phoneNumber":"9876543210"
        }
        """.formatted(
                company.getCompanyId(),
                role.getRoleId(),
                department.getDepartmentId(),
                email);

        mockMvc.perform(
                post("/api/v1/users")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(status().isOk());

        assertTrue(
                userRepository.existsByEmail(
                        email));
    }

    @Test
    void createUserShouldFailWhenEmailExists()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        Role role =
                testDataFactory.createRole();

        Department department =
                testDataFactory.createDepartment(
                        company);

        String email =
                "duplicate"
                        + System.nanoTime()
                        + "@test.com";

        String requestBody = """
        {
            "companyId":"%s",
            "roleId":"%s",
            "departmentId":"%s",
            "fullName":"Test User",
            "email":"%s",
            "password":"Password123",
            "phoneNumber":"9876543210"
        }
        """.formatted(
                company.getCompanyId(),
                role.getRoleId(),
                department.getDepartmentId(),
                email);

        mockMvc.perform(
                post("/api/v1/users")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(status().isOk());

        mockMvc.perform(
                post("/api/v1/users")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllUsersShouldReturnData()
            throws Exception {

        Company company =
                testDataFactory.createCompany();

        Role role =
                testDataFactory.createRole();

        Department department =
                testDataFactory.createDepartment(
                        company);

        testDataFactory.createUser(
                company,
                role,
                department);

        mockMvc.perform(
                get("/api/v1/users"))
                .andExpect(status().isOk());
    }

    @Test
    void getUserByIdShouldReturnUser()
            throws Exception {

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

        mockMvc.perform(
                get("/api/v1/users/"
                        + user.getUserId()))
                .andExpect(status().isOk());
    }

    @Test
    void getUserByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/users/"
                        + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateUserShouldUpdateData()
            throws Exception {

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

        String updateRequest = """
        {
            "fullName":"Updated User",
            "email":"updated@test.com",
            "phoneNumber":"9999999999",
            "status":"ACTIVE"
        }
        """;

        mockMvc.perform(
                put("/api/v1/users/"
                        + user.getUserId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                updateRequest))
                .andExpect(status().isOk());

        User updated =
                userRepository.findById(
                        user.getUserId())
                        .orElseThrow();

        assertEquals(
                "Updated User",
                updated.getFullName());
    }

    @Test
    void deleteUserShouldMarkInactive()
            throws Exception {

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

        mockMvc.perform(
                delete("/api/v1/users/"
                        + user.getUserId()))
                .andExpect(status().isOk());

        User deleted =
                userRepository.findById(
                        user.getUserId())
                        .orElseThrow();

        assertEquals(
                UserStatus.INACTIVE,
                deleted.getStatus());
    }

    @Test
    void deleteUserShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/users/"
                        + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}