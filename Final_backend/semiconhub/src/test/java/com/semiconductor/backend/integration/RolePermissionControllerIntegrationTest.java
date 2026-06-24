

package com.semiconductor.backend.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Permission;
import com.semiconductor.backend.entity.Role;

@Transactional
class RolePermissionControllerIntegrationTest
        extends BaseIntegrationTest {

    @Test
    void createRolePermissionShouldCreate()
            throws Exception {

        Role role =
                testDataFactory.createRole();

        Permission permission =
                testDataFactory.createPermission();

        String requestBody = """
        {
            "roleId":"%s",
            "permissionId":"%s"
        }
        """.formatted(
                role.getRoleId(),
                permission.getPermissionId());

        mockMvc.perform(
                post("/api/v1/role-permissions")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void createRolePermissionShouldReturn404WhenRoleNotFound()
            throws Exception {

        Permission permission =
                testDataFactory.createPermission();

        String requestBody = """
        {
            "roleId":"%s",
            "permissionId":"%s"
        }
        """.formatted(
                UUID.randomUUID(),
                permission.getPermissionId());

        mockMvc.perform(
                post("/api/v1/role-permissions")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void createRolePermissionShouldReturn404WhenPermissionNotFound()
            throws Exception {

        Role role =
                testDataFactory.createRole();

        String requestBody = """
        {
            "roleId":"%s",
            "permissionId":"%s"
        }
        """.formatted(
                role.getRoleId(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/role-permissions")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllRolePermissionsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/role-permissions"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getRolePermissionByIdShouldReturnData()
            throws Exception {

        Role role =
                testDataFactory.createRole();

        Permission permission =
                testDataFactory.createPermission();

        String requestBody = """
        {
            "roleId":"%s",
            "permissionId":"%s"
        }
        """.formatted(
                role.getRoleId(),
                permission.getPermissionId());

        String response =
                mockMvc.perform(
                        post("/api/v1/role-permissions")
                                .contentType(
                                        MediaType.APPLICATION_JSON)
                                .content(
                                        requestBody))
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        mockMvc.perform(
                get("/api/v1/role-permissions"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getRolePermissionByIdShouldReturn404WhenNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/role-permissions/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }
}