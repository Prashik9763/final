package com.semiconductor.backend.service;

import java.util.List;
import java.util.UUID;

import com.semiconductor.backend.dto.request.CreatePermissionRequestDto;
import com.semiconductor.backend.dto.request.UpdatePermissionRequestDto;
import com.semiconductor.backend.dto.response.PermissionResponseDto;

public interface PermissionService {

    PermissionResponseDto createPermission(
            CreatePermissionRequestDto request);

    PermissionResponseDto getPermissionById(
            UUID permissionId);

    List<PermissionResponseDto> getAllPermissions();
    
    PermissionResponseDto updatePermission(
            UUID permissionId,
            UpdatePermissionRequestDto request);

    void deletePermission(UUID permissionId);
}