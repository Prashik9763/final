package com.semiconductor.backend.service;

import java.util.List;
import java.util.UUID;

import com.semiconductor.backend.dto.request.CreateRoleRequestDto;
import com.semiconductor.backend.dto.request.UpdateRoleRequestDto;
import com.semiconductor.backend.dto.response.RoleResponseDto;

public interface RoleService {

    RoleResponseDto createRole(
            CreateRoleRequestDto request);

    RoleResponseDto getRoleById(
            UUID roleId);

    List<RoleResponseDto> getAllRoles();
    
    RoleResponseDto updateRole(
            UUID roleId,
            UpdateRoleRequestDto request);
    
    void deleteRole(UUID roleId);
}