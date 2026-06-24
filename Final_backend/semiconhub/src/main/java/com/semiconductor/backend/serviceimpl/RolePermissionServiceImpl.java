
package com.semiconductor.backend.serviceimpl;

import com.semiconductor.backend.common.exception.BadRequestException;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateRolePermissionRequestDto;
import com.semiconductor.backend.dto.request.UpdateRolePermissionRequestDto;
import com.semiconductor.backend.dto.response.RolePermissionResponseDto;
import com.semiconductor.backend.entity.Permission;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.RolePermission;
import com.semiconductor.backend.repository.PermissionRepository;
import com.semiconductor.backend.repository.RolePermissionRepository;
import com.semiconductor.backend.repository.RoleRepository;
import com.semiconductor.backend.service.RolePermissionService;

import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RolePermissionServiceImpl
        implements RolePermissionService {

    private final RolePermissionRepository rolePermissionRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RolePermissionServiceImpl(
            RolePermissionRepository rolePermissionRepository,
            RoleRepository roleRepository,
            PermissionRepository permissionRepository) {

        this.rolePermissionRepository = rolePermissionRepository;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    @Override
    public RolePermissionResponseDto createRolePermission(
            CreateRolePermissionRequestDto request) {

        Role role =
                roleRepository.findById(request.getRoleId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Role not found"));

        Permission permission =
                permissionRepository.findById(
                                request.getPermissionId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Permission not found"));
        
        if (rolePermissionRepository
                .existsByRoleAndPermission(
                        role,
                        permission)) {

            throw new BadRequestException(
                    "Role Permission already exists");
        }


        RolePermission rolePermission =
                new RolePermission();

        rolePermission.setRole(role);
        rolePermission.setPermission(permission);

        RolePermission saved =
                rolePermissionRepository.save(
                        rolePermission);

        return mapToResponse(saved);
    }

    @Override
    public RolePermissionResponseDto getRolePermissionById(
            UUID rolePermissionId) {

        RolePermission rolePermission =
                rolePermissionRepository.findById(
                                rolePermissionId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Role Permission not found"));

        return mapToResponse(rolePermission);
    }

    @Override
    public List<RolePermissionResponseDto>
            getAllRolePermissions() {

        return rolePermissionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public RolePermissionResponseDto updateRolePermission(UUID rolePermissionId, UpdateRolePermissionRequestDto request) {
        RolePermission rolePermission = rolePermissionRepository.findById(rolePermissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Role Permission not found"));

        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));

        Permission permission = permissionRepository.findById(request.getPermissionId())
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found"));

        if (!rolePermission.getRole().equals(role) || !rolePermission.getPermission().equals(permission)) {
            if (rolePermissionRepository.existsByRoleAndPermission(role, permission)) {
                throw new BadRequestException("Role Permission already exists");
            }
        }

        rolePermission.setRole(role);
        rolePermission.setPermission(permission);

        return mapToResponse(rolePermissionRepository.save(rolePermission));
    }

    @Override
    public void deleteRolePermission(UUID rolePermissionId) {
        if (!rolePermissionRepository.existsById(rolePermissionId)) {
            throw new ResourceNotFoundException("Role Permission not found");
        }
        rolePermissionRepository.deleteById(rolePermissionId);
    }

    private RolePermissionResponseDto mapToResponse(
            RolePermission rolePermission) {

        RolePermissionResponseDto dto =
                new RolePermissionResponseDto();

        dto.setRolePermissionId(
                rolePermission.getRolePermissionId());

        dto.setRoleId(
                rolePermission.getRole().getRoleId());

        dto.setRoleName(
                rolePermission.getRole().getRoleName());

        dto.setPermissionId(
                rolePermission.getPermission()
                        .getPermissionId());

        dto.setPermissionName(
                rolePermission.getPermission()
                        .getPermissionName());

        return dto;
    }
}

