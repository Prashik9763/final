package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreatePermissionRequestDto;
import com.semiconductor.backend.dto.request.UpdatePermissionRequestDto;
import com.semiconductor.backend.dto.response.PermissionResponseDto;
import com.semiconductor.backend.entity.Permission;
import com.semiconductor.backend.repository.PermissionRepository;
import com.semiconductor.backend.serviceimpl.PermissionServiceImpl;

@ExtendWith(MockitoExtension.class)
class PermissionServiceImplTest {

    @Mock
    private PermissionRepository permissionRepository;

    @InjectMocks
    private PermissionServiceImpl service;

    @Test
    void createPermission_ShouldReturnResponse() {

        CreatePermissionRequestDto request =
                new CreatePermissionRequestDto();

        request.setPermissionName(
                "CREATE_USER");

        request.setModuleName(
                "USER");

        Permission permission =
                new Permission();

        permission.setPermissionId(
                UUID.randomUUID());

        permission.setPermissionName(
                "CREATE_USER");

        permission.setModuleName(
                "USER");

        when(permissionRepository
                .existsByPermissionName(
                        "CREATE_USER"))
                .thenReturn(false);

        when(permissionRepository
                .save(any(Permission.class)))
                .thenReturn(permission);

        PermissionResponseDto response =
                service.createPermission(
                        request);

        assertNotNull(response);

        assertEquals(
                "CREATE_USER",
                response.getPermissionName());

        verify(permissionRepository)
                .save(any(Permission.class));
    }

    @Test
    void createPermission_WhenAlreadyExists_ShouldThrowException() {

        CreatePermissionRequestDto request =
                new CreatePermissionRequestDto();

        request.setPermissionName(
                "CREATE_USER");

        when(permissionRepository
                .existsByPermissionName(
                        "CREATE_USER"))
                .thenReturn(true);

        assertThrows(
                BadRequestException.class,
                () -> service.createPermission(
                        request));
    }

    @Test
    void getPermissionById_ShouldReturnResponse() {

        UUID permissionId =
                UUID.randomUUID();

        Permission permission =
                new Permission();

        permission.setPermissionId(
                permissionId);

        permission.setPermissionName(
                "CREATE_USER");

        when(permissionRepository
                .findById(permissionId))
                .thenReturn(
                        Optional.of(permission));

        PermissionResponseDto response =
                service.getPermissionById(
                        permissionId);

        assertNotNull(response);

        assertEquals(
                permissionId,
                response.getPermissionId());
    }

    @Test
    void getPermissionById_WhenNotFound_ShouldThrowException() {

        UUID permissionId =
                UUID.randomUUID();

        when(permissionRepository
                .findById(permissionId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getPermissionById(
                        permissionId));
    }

    @Test
    void updatePermission_ShouldUpdateFields() {

        UUID permissionId =
                UUID.randomUUID();

        Permission permission =
                new Permission();

        permission.setPermissionId(
                permissionId);

        permission.setPermissionName(
                "OLD_PERMISSION");

        permission.setModuleName(
                "OLD_MODULE");

        UpdatePermissionRequestDto request =
                new UpdatePermissionRequestDto();

        request.setPermissionName(
                "NEW_PERMISSION");

        request.setModuleName(
                "NEW_MODULE");

        when(permissionRepository
                .findById(permissionId))
                .thenReturn(
                        Optional.of(permission));

        when(permissionRepository
                .existsByPermissionNameIgnoreCase(
                        "NEW_PERMISSION"))
                .thenReturn(false);

        when(permissionRepository
                .save(any(Permission.class)))
                .thenReturn(permission);

        PermissionResponseDto response =
                service.updatePermission(
                        permissionId,
                        request);

        assertEquals(
                "NEW_PERMISSION",
                response.getPermissionName());

        assertEquals(
                "NEW_MODULE",
                response.getModuleName());
    }

    @Test
    void updatePermission_WhenDuplicateName_ShouldThrowException() {

        UUID permissionId =
                UUID.randomUUID();

        Permission permission =
                new Permission();

        permission.setPermissionId(
                permissionId);

        permission.setPermissionName(
                "OLD_PERMISSION");

        UpdatePermissionRequestDto request =
                new UpdatePermissionRequestDto();

        request.setPermissionName(
                "NEW_PERMISSION");

        when(permissionRepository
                .findById(permissionId))
                .thenReturn(
                        Optional.of(permission));

        when(permissionRepository
                .existsByPermissionNameIgnoreCase(
                        "NEW_PERMISSION"))
                .thenReturn(true);

        assertThrows(
                BadRequestException.class,
                () -> service.updatePermission(
                        permissionId,
                        request));
    }

    @Test
    void getAllPermissions_ShouldReturnList() {

        Permission permission =
                new Permission();

        permission.setPermissionId(
                UUID.randomUUID());

        when(permissionRepository.findAll())
                .thenReturn(
                        java.util.List.of(permission));

        assertEquals(
                1,
                service.getAllPermissions().size());
    }
}