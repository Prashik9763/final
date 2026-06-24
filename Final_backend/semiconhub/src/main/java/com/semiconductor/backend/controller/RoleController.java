
package com.semiconductor.backend.controller;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateRoleRequestDto;
import com.semiconductor.backend.dto.request.UpdateRoleRequestDto;
import com.semiconductor.backend.dto.response.RoleResponseDto;
import com.semiconductor.backend.service.RoleService;

import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/roles")
@SecurityRequirement(name = "bearerAuth")
public class RoleController {

    private final RoleService roleService;

    public RoleController(
            RoleService roleService) {

        this.roleService = roleService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RoleResponseDto>>
            createRole(
                    @Valid
                    @RequestBody
                    CreateRoleRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Role created successfully",
                        roleService.createRole(
                                request)));
    }

    @PutMapping("/{roleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RoleResponseDto>>
            updateRole(
                    @PathVariable UUID roleId,
                    @Valid
                    @RequestBody
                    UpdateRoleRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Role updated successfully",
                        roleService.updateRole(
                                roleId,
                                request)));
    }
    
    
    

@DeleteMapping("/{roleId}")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<ApiResponse<String>>
        deleteRole(
                @PathVariable UUID roleId) {

    roleService.deleteRole(roleId);

    return ResponseEntity.ok(
            new ApiResponse<>(
                    true,
                    "Role deleted successfully",
                    null));
}

    @GetMapping("/{roleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RoleResponseDto>>
            getRoleById(
                    @PathVariable UUID roleId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Role fetched successfully",
                        roleService.getRoleById(
                                roleId)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANUFACTURER','DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<List<RoleResponseDto>>>
            getAllRoles(
                    Authentication authentication) {

        List<RoleResponseDto> roles =
                roleService.getAllRoles();

        String authorityName =
                authentication.getAuthorities()
                        .stream()
                        .map(authority -> authority.getAuthority())
                        .findFirst()
                        .orElse("");

        if ("ROLE_ADMIN".equalsIgnoreCase(authorityName)) {
            return ResponseEntity.ok(
                    new ApiResponse<>(
                            true,
                            "Roles fetched successfully",
                            roles));
        }

        String roleFamily =
                authorityName.replace("ROLE_", "").toUpperCase();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Roles fetched successfully",
                        roles.stream()
                                .filter(role -> isRoleVisibleToFamily(
                                        role.getRoleName(),
                                        roleFamily))
                                .collect(Collectors.toList())));
    }

    private boolean isRoleVisibleToFamily(
            String roleName,
            String roleFamily) {

        String value =
                roleName == null ? "" : roleName.toUpperCase();

        return switch (roleFamily) {
            case "MANUFACTURER" -> value.contains("MANUFACTURER")
                    || value.contains("PRODUCTION")
                    || value.contains("QUALITY")
                    || value.contains("SALES")
                    || value.contains("DEPARTMENT");
            case "DESIGN_HOUSE" -> value.contains("DESIGN")
                    || value.contains("PROJECT");
            default -> false;
        };
    }
}
