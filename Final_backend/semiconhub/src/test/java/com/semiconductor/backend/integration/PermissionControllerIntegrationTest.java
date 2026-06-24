package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Permission;
import com.semiconductor.backend.repository.PermissionRepository;

class PermissionControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private PermissionRepository permissionRepository;

    @Test
    void createPermissionShouldPersistPermission()
            throws Exception {

        String permissionName =
                "PERMISSION_"
                        + UUID.randomUUID()
                                .toString()
                                .substring(0, 8);

        String requestBody = """
        {
            "permissionName":"%s",
            "moduleName":"USER"
        }
        """.formatted(permissionName);

        mockMvc.perform(
                post("/api/v1/permissions")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());

        assertTrue(
                permissionRepository
                        .existsByPermissionName(
                                permissionName));
    }

    @Test
    void createPermissionShouldReturnBadRequestWhenDuplicate()
            throws Exception {

        Permission permission =
                testDataFactory.createPermission();

        String requestBody = """
        {
            "permissionName":"%s",
            "moduleName":"USER"
        }
        """.formatted(
                permission.getPermissionName());

        mockMvc.perform(
                post("/api/v1/permissions")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isBadRequest());
    }

    @Test
    void getAllPermissionsShouldReturnData()
            throws Exception {

        testDataFactory.createPermission();

        mockMvc.perform(
                get("/api/v1/permissions"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getPermissionByIdShouldReturnPermission()
            throws Exception {

        Permission permission =
                testDataFactory.createPermission();

        mockMvc.perform(
                get("/api/v1/permissions/"
                        + permission.getPermissionId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getPermissionByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/permissions/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updatePermissionShouldUpdateData()
            throws Exception {

        Permission permission =
                testDataFactory.createPermission();

        String updateRequest = """
        {
            "permissionName":"UPDATED_PERMISSION",
            "moduleName":"RFQ"
        }
        """;

        mockMvc.perform(
                put("/api/v1/permissions/"
                        + permission.getPermissionId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                updateRequest))
                .andExpect(
                        status().isOk());

        Permission updated =
                permissionRepository.findById(
                        permission.getPermissionId())
                        .orElseThrow();

        assertEquals(
                "UPDATED_PERMISSION",
                updated.getPermissionName());

        assertEquals(
                "RFQ",
                updated.getModuleName());
    }

    @Test
    void updatePermissionShouldReturnNotFound()
            throws Exception {

        String updateRequest = """
        {
            "permissionName":"UPDATED_PERMISSION",
            "moduleName":"RFQ"
        }
        """;

        mockMvc.perform(
                put("/api/v1/permissions/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                updateRequest))
                .andExpect(
                        status().isNotFound());
    }
}