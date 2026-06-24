
package com.semiconductor.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateRolePermissionRequestDto;
import com.semiconductor.backend.dto.request.UpdateRolePermissionRequestDto;
import com.semiconductor.backend.dto.response.RolePermissionResponseDto;
import com.semiconductor.backend.service.RolePermissionService;

import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/role-permissions")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class RolePermissionController {

    private final RolePermissionService rolePermissionService;

    public RolePermissionController(
            RolePermissionService rolePermissionService) {

        this.rolePermissionService = rolePermissionService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RolePermissionResponseDto>>
            createRolePermission(
                    @Valid
                    @RequestBody
                    CreateRolePermissionRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Role Permission created successfully",
                        rolePermissionService
                                .createRolePermission(
                                        request)));
    }

    @GetMapping("/{rolePermissionId}")
    public ResponseEntity<ApiResponse<RolePermissionResponseDto>>
            getRolePermissionById(
                    @PathVariable UUID rolePermissionId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Role Permission fetched successfully",
                        rolePermissionService
                                .getRolePermissionById(
                                        rolePermissionId)));
    }

    @GetMapping
    public ResponseEntity<
            ApiResponse<List<RolePermissionResponseDto>>>
            getAllRolePermissions() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Role Permissions fetched successfully",
                        rolePermissionService
                                .getAllRolePermissions()));
    }

    @PutMapping("/{rolePermissionId}")
    public ResponseEntity<ApiResponse<RolePermissionResponseDto>>
            updateRolePermission(
                    @PathVariable UUID rolePermissionId,
                    @Valid
                    @RequestBody
                    UpdateRolePermissionRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Role Permission updated successfully",
                        rolePermissionService.updateRolePermission(rolePermissionId, request)));
    }

    @DeleteMapping("/{rolePermissionId}")
    public ResponseEntity<ApiResponse<Void>>
            deleteRolePermission(
                    @PathVariable UUID rolePermissionId) {

        rolePermissionService.deleteRolePermission(rolePermissionId);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Role Permission deleted successfully",
                        null));
    }
}