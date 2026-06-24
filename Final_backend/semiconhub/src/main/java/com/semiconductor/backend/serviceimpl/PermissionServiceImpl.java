package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreatePermissionRequestDto;
import com.semiconductor.backend.dto.request.UpdatePermissionRequestDto;
import com.semiconductor.backend.dto.response.PermissionResponseDto;
import com.semiconductor.backend.entity.Permission;
import com.semiconductor.backend.repository.PermissionRepository;
import com.semiconductor.backend.service.PermissionService;

import jakarta.transaction.Transactional;

import com.semiconductor.backend.common.exception.BadRequestException;
@Service
@Transactional
public class PermissionServiceImpl
        implements PermissionService {

    private final PermissionRepository permissionRepository;

    public PermissionServiceImpl(
            PermissionRepository permissionRepository) {

        this.permissionRepository =
                permissionRepository;
    }
    

@Override
public PermissionResponseDto updatePermission(
        UUID permissionId,
        UpdatePermissionRequestDto request) {

    Permission permission =
            permissionRepository.findById(permissionId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Permission not found"));

    if (!request.getPermissionName()
            .equalsIgnoreCase(
                    permission.getPermissionName())
            &&
            permissionRepository
                    .existsByPermissionNameIgnoreCase(
                            request.getPermissionName())) {

        throw new BadRequestException(
                "Permission already exists");
    }

    permission.setPermissionName(
            request.getPermissionName());

    permission.setModuleName(
            request.getModuleName());

    Permission updatedPermission =
            permissionRepository.save(permission);

    return mapToResponse(updatedPermission);
}



    @Override
    public PermissionResponseDto createPermission(
            CreatePermissionRequestDto request) {

        Permission permission =
                new Permission();

        permission.setPermissionName(
                request.getPermissionName());

        permission.setModuleName(
                request.getModuleName());
        
        if (permissionRepository
                .existsByPermissionName(
                        request.getPermissionName())) {

            throw new BadRequestException(
                    "Permission already exists");
        }
        

        Permission savedPermission =
                permissionRepository.save(
                        permission);

        return mapToResponse(
                savedPermission);
    }

    @Override
    public PermissionResponseDto getPermissionById(
            UUID permissionId) {

        Permission permission =
                permissionRepository.findById(
                                permissionId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Permission not found"));

        return mapToResponse(
                permission);
    }

    @Override
    public List<PermissionResponseDto>
            getAllPermissions() {

        return permissionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deletePermission(UUID permissionId) {
        if (!permissionRepository.existsById(permissionId)) {
            throw new ResourceNotFoundException("Permission not found");
        }
        permissionRepository.deleteById(permissionId);
    }

    private PermissionResponseDto mapToResponse(
            Permission permission) {

        PermissionResponseDto dto =
                new PermissionResponseDto();

        dto.setPermissionId(
                permission.getPermissionId());

        dto.setPermissionName(
                permission.getPermissionName());

        dto.setModuleName(
                permission.getModuleName());

        return dto;
    }
}
