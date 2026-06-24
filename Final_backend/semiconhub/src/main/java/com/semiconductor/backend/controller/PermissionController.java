
package com.semiconductor.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreatePermissionRequestDto;
import com.semiconductor.backend.dto.request.UpdatePermissionRequestDto;
import com.semiconductor.backend.dto.response.PermissionResponseDto;
import com.semiconductor.backend.service.PermissionService;

import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/permissions")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(
            PermissionService permissionService) {

        this.permissionService =
                permissionService;
    }

@PutMapping("/{permissionId}")
public ResponseEntity<ApiResponse<PermissionResponseDto>>
        updatePermission(
        		
                @PathVariable UUID permissionId,
                @Valid
                @RequestBody
                UpdatePermissionRequestDto request) {

    return ResponseEntity.ok(
            new ApiResponse<>(
                    true,
                    "Permission updated successfully",
                    permissionService.updatePermission(
                            permissionId,
                            request)));
}



    @PostMapping
    public ResponseEntity<
            ApiResponse<PermissionResponseDto>>
            createPermission(
                    @Valid
                    @RequestBody
                    CreatePermissionRequestDto request) {

        PermissionResponseDto response =
                permissionService.createPermission(
                        request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Permission created successfully",
                        response));
    }

    @GetMapping("/{permissionId}")
    public ResponseEntity<
            ApiResponse<PermissionResponseDto>>
            getPermissionById(
                    @PathVariable
                    UUID permissionId) {

        PermissionResponseDto response =
                permissionService.getPermissionById(
                        permissionId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Permission fetched successfully",
                        response));
    }

    @GetMapping
    public ResponseEntity<
            ApiResponse<List<PermissionResponseDto>>>
            getAllPermissions() {

        List<PermissionResponseDto> response =
                permissionService.getAllPermissions();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Permissions fetched successfully",
                        response));
    }

    @DeleteMapping("/{permissionId}")
    public ResponseEntity<ApiResponse<Void>>
            deletePermission(
                    @PathVariable UUID permissionId) {

        permissionService.deletePermission(permissionId);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Permission deleted successfully",
                        null));
    }
}