package com.semiconductor.backend.service;

import java.util.List;
import java.util.UUID;

import com.semiconductor.backend.dto.request.CreateRolePermissionRequestDto;
import com.semiconductor.backend.dto.request.UpdateRolePermissionRequestDto;
import com.semiconductor.backend.dto.response.RolePermissionResponseDto;

public interface RolePermissionService {

    RolePermissionResponseDto createRolePermission(
            CreateRolePermissionRequestDto request);

    RolePermissionResponseDto getRolePermissionById(
            UUID rolePermissionId);

    List<RolePermissionResponseDto>
            getAllRolePermissions();

    RolePermissionResponseDto updateRolePermission(
            UUID rolePermissionId,
            UpdateRolePermissionRequestDto request);

    void deleteRolePermission(
            UUID rolePermissionId);
}