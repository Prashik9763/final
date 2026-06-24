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

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateRolePermissionRequestDto;
import com.semiconductor.backend.dto.response.RolePermissionResponseDto;
import com.semiconductor.backend.entity.Permission;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.RolePermission;
import com.semiconductor.backend.repository.PermissionRepository;
import com.semiconductor.backend.repository.RolePermissionRepository;
import com.semiconductor.backend.repository.RoleRepository;
import com.semiconductor.backend.serviceimpl.RolePermissionServiceImpl;

@ExtendWith(MockitoExtension.class)
class RolePermissionServiceImplTest {

    @Mock
    private RolePermissionRepository rolePermissionRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PermissionRepository permissionRepository;

    @InjectMocks
    private RolePermissionServiceImpl service;

    @Test
    void createRolePermission_ShouldReturnResponse() {

        UUID roleId = UUID.randomUUID();
        UUID permissionId = UUID.randomUUID();

        CreateRolePermissionRequestDto request =
                new CreateRolePermissionRequestDto();

        request.setRoleId(roleId);
        request.setPermissionId(permissionId);

        Role role = new Role();
        role.setRoleId(roleId);
        role.setRoleName("ADMIN");

        Permission permission =
                new Permission();

        permission.setPermissionId(permissionId);
        permission.setPermissionName("CREATE_USER");

        RolePermission rolePermission =
                new RolePermission();

        rolePermission.setRolePermissionId(
                UUID.randomUUID());

        rolePermission.setRole(role);
        rolePermission.setPermission(permission);

        when(roleRepository.findById(roleId))
                .thenReturn(Optional.of(role));

        when(permissionRepository.findById(permissionId))
                .thenReturn(Optional.of(permission));

        when(rolePermissionRepository.save(
                any(RolePermission.class)))
                .thenReturn(rolePermission);

        RolePermissionResponseDto response =
                service.createRolePermission(request);

        assertNotNull(response);

        assertEquals(
                "ADMIN",
                response.getRoleName());

        assertEquals(
                "CREATE_USER",
                response.getPermissionName());

        verify(rolePermissionRepository)
                .save(any(RolePermission.class));
    }

    @Test
    void createRolePermission_WhenRoleNotFound_ShouldThrowException() {

        UUID roleId = UUID.randomUUID();

        CreateRolePermissionRequestDto request =
                new CreateRolePermissionRequestDto();

        request.setRoleId(roleId);
        request.setPermissionId(UUID.randomUUID());

        when(roleRepository.findById(roleId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createRolePermission(request));
    }

    @Test
    void createRolePermission_WhenPermissionNotFound_ShouldThrowException() {

        UUID roleId = UUID.randomUUID();
        UUID permissionId = UUID.randomUUID();

        CreateRolePermissionRequestDto request =
                new CreateRolePermissionRequestDto();

        request.setRoleId(roleId);
        request.setPermissionId(permissionId);

        Role role = new Role();
        role.setRoleId(roleId);

        when(roleRepository.findById(roleId))
                .thenReturn(Optional.of(role));

        when(permissionRepository.findById(permissionId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createRolePermission(request));
    }

    @Test
    void getRolePermissionById_ShouldReturnResponse() {

        UUID rolePermissionId =
                UUID.randomUUID();

        Role role = new Role();
        role.setRoleId(UUID.randomUUID());
        role.setRoleName("ADMIN");

        Permission permission =
                new Permission();

        permission.setPermissionId(
                UUID.randomUUID());

        permission.setPermissionName(
                "CREATE_USER");

        RolePermission rolePermission =
                new RolePermission();

        rolePermission.setRolePermissionId(
                rolePermissionId);

        rolePermission.setRole(role);
        rolePermission.setPermission(permission);

        when(rolePermissionRepository.findById(
                rolePermissionId))
                .thenReturn(
                        Optional.of(rolePermission));

        RolePermissionResponseDto response =
                service.getRolePermissionById(
                        rolePermissionId);

        assertNotNull(response);

        assertEquals(
                rolePermissionId,
                response.getRolePermissionId());
    }

    @Test
    void getRolePermissionById_WhenNotFound_ShouldThrowException() {

        UUID rolePermissionId =
                UUID.randomUUID();

        when(rolePermissionRepository.findById(
                rolePermissionId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getRolePermissionById(
                        rolePermissionId));
    }

    @Test
    void getAllRolePermissions_ShouldReturnList() {

        Role role = new Role();
        role.setRoleId(UUID.randomUUID());
        role.setRoleName("ADMIN");

        Permission permission =
                new Permission();

        permission.setPermissionId(
                UUID.randomUUID());

        permission.setPermissionName(
                "CREATE_USER");

        RolePermission rolePermission =
                new RolePermission();

        rolePermission.setRolePermissionId(
                UUID.randomUUID());

        rolePermission.setRole(role);
        rolePermission.setPermission(permission);

        when(rolePermissionRepository.findAll())
                .thenReturn(
                        java.util.List.of(rolePermission));

        assertEquals(
                1,
                service.getAllRolePermissions().size());
    }
}