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
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.RoleRepository;

@Transactional
class RoleControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private RoleRepository roleRepository;

    @Test
    void createRoleShouldCreateRole()
            throws Exception {

        String requestBody = """
        {
            "roleName":"ADMIN_ROLE",
            "roleDescription":"Administrator Role"
        }
        """;

        mockMvc.perform(
                post("/api/v1/roles")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        assertTrue(
                roleRepository.existsByRoleName(
                        "ADMIN_ROLE"));
    }

    @Test
    void createRoleShouldFailWhenDuplicateRoleName()
            throws Exception {

        Role role =
                testDataFactory.createRole();

        String requestBody = """
        {
            "roleName":"%s",
            "roleDescription":"Duplicate Role"
        }
        """.formatted(
                role.getRoleName());

        mockMvc.perform(
                post("/api/v1/roles")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isBadRequest());
    }

    @Test
    void createRoleShouldFailWhenRoleNameMissing()
            throws Exception {

        String requestBody = """
        {
            "roleDescription":"Missing Name"
        }
        """;

        mockMvc.perform(
                post("/api/v1/roles")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isBadRequest());
    }

    @Test
    void getAllRolesShouldReturnRoles()
            throws Exception {

        testDataFactory.createRole();

        mockMvc.perform(
                get("/api/v1/roles"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getRoleByIdShouldReturnRole()
            throws Exception {

        Role role =
                testDataFactory.createRole();

        mockMvc.perform(
                get("/api/v1/roles/"
                        + role.getRoleId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getRoleByIdShouldReturn404WhenNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/roles/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateRoleShouldUpdateRole()
            throws Exception {

        Role role =
                testDataFactory.createRole();

        String requestBody = """
        {
            "roleName":"UPDATED_ROLE",
            "roleDescription":"Updated Description"
        }
        """;

        mockMvc.perform(
                put("/api/v1/roles/"
                        + role.getRoleId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        Role updatedRole =
                roleRepository.findById(
                        role.getRoleId())
                        .orElseThrow();

        assertEquals(
                "UPDATED_ROLE",
                updatedRole.getRoleName());

        assertEquals(
                "Updated Description",
                updatedRole.getRoleDescription());
    }

    @Test
    void updateRoleShouldReturn404WhenNotFound()
            throws Exception {

        String requestBody = """
        {
            "roleName":"UPDATED_ROLE",
            "roleDescription":"Updated Description"
        }
        """;

        mockMvc.perform(
                put("/api/v1/roles/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateRoleShouldFailWhenDuplicateRoleName()
            throws Exception {

        Role role1 =
                testDataFactory.createRole();

        Role role2 =
                testDataFactory.createRole();

        String requestBody = """
        {
            "roleName":"%s",
            "roleDescription":"Duplicate"
        }
        """.formatted(
                role1.getRoleName());

        mockMvc.perform(
                put("/api/v1/roles/"
                        + role2.getRoleId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isBadRequest());
    }

    @Test
    void deleteRoleShouldSoftDeleteRole()
            throws Exception {

        Role role =
                testDataFactory.createRole();

        mockMvc.perform(
                delete("/api/v1/roles/"
                        + role.getRoleId()))
                .andExpect(
                        status().isOk());

        Role deletedRole =
                roleRepository.findById(
                        role.getRoleId())
                        .orElseThrow();

        assertEquals(
                Status.INACTIVE,
                deletedRole.getStatus());
    }

    @Test
    void deleteRoleShouldReturn404WhenNotFound()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/roles/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }
}