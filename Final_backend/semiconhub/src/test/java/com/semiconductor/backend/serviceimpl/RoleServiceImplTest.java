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
import com.semiconductor.backend.dto.request.CreateRoleRequestDto;
import com.semiconductor.backend.dto.request.UpdateRoleRequestDto;
import com.semiconductor.backend.dto.response.RoleResponseDto;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.RoleRepository;
import com.semiconductor.backend.serviceimpl.RoleServiceImpl;

@ExtendWith(MockitoExtension.class)
class RoleServiceImplTest {

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private RoleServiceImpl service;

    @Test
    void createRole_ShouldReturnResponse() {

        CreateRoleRequestDto request =
                new CreateRoleRequestDto();

        request.setRoleName("ADMIN");
        request.setRoleDescription("Administrator");

        Role role = new Role();

        role.setRoleId(UUID.randomUUID());
        role.setRoleName("ADMIN");
        role.setRoleDescription("Administrator");

        when(roleRepository.existsByRoleName("ADMIN"))
                .thenReturn(false);

        when(roleRepository.save(any(Role.class)))
                .thenReturn(role);

        RoleResponseDto response =
                service.createRole(request);

        assertNotNull(response);

        assertEquals(
                "ADMIN",
                response.getRoleName());

        verify(roleRepository)
                .save(any(Role.class));
    }

    @Test
    void createRole_WhenAlreadyExists_ShouldThrowException() {

        CreateRoleRequestDto request =
                new CreateRoleRequestDto();

        request.setRoleName("ADMIN");

        when(roleRepository.existsByRoleName("ADMIN"))
                .thenReturn(true);

        assertThrows(
                BadRequestException.class,
                () -> service.createRole(request));
    }

    @Test
    void getRoleById_ShouldReturnResponse() {

        UUID roleId = UUID.randomUUID();

        Role role = new Role();

        role.setRoleId(roleId);
        role.setRoleName("ADMIN");

        when(roleRepository.findById(roleId))
                .thenReturn(Optional.of(role));

        RoleResponseDto response =
                service.getRoleById(roleId);

        assertNotNull(response);

        assertEquals(
                roleId,
                response.getRoleId());
    }

    @Test
    void getRoleById_WhenNotFound_ShouldThrowException() {

        UUID roleId = UUID.randomUUID();

        when(roleRepository.findById(roleId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getRoleById(roleId));
    }

    @Test
    void updateRole_ShouldUpdateFields() {

        UUID roleId = UUID.randomUUID();

        Role role = new Role();

        role.setRoleId(roleId);
        role.setRoleName("OLD_ROLE");
        role.setRoleDescription("Old Description");

        UpdateRoleRequestDto request =
                new UpdateRoleRequestDto();

        request.setRoleName("NEW_ROLE");
        request.setRoleDescription("New Description");

        when(roleRepository.findById(roleId))
                .thenReturn(Optional.of(role));

        when(roleRepository.existsByRoleName("NEW_ROLE"))
                .thenReturn(false);

        when(roleRepository.save(any(Role.class)))
                .thenReturn(role);

        RoleResponseDto response =
                service.updateRole(
                        roleId,
                        request);

        assertEquals(
                "NEW_ROLE",
                response.getRoleName());

        assertEquals(
                "New Description",
                response.getRoleDescription());
    }

    @Test
    void updateRole_WhenDuplicateRoleName_ShouldThrowException() {

        UUID roleId = UUID.randomUUID();

        Role role = new Role();

        role.setRoleId(roleId);
        role.setRoleName("OLD_ROLE");

        UpdateRoleRequestDto request =
                new UpdateRoleRequestDto();

        request.setRoleName("NEW_ROLE");

        when(roleRepository.findById(roleId))
                .thenReturn(Optional.of(role));

        when(roleRepository.existsByRoleName("NEW_ROLE"))
                .thenReturn(true);

        assertThrows(
                BadRequestException.class,
                () -> service.updateRole(
                        roleId,
                        request));
    }

    @Test
    void deleteRole_ShouldSetInactiveStatus() {

        UUID roleId = UUID.randomUUID();

        Role role = new Role();

        role.setRoleId(roleId);
        role.setStatus(Status.ACTIVE);

        when(roleRepository.findById(roleId))
                .thenReturn(Optional.of(role));

        service.deleteRole(roleId);

        assertEquals(
                Status.INACTIVE,
                role.getStatus());

        verify(roleRepository)
                .save(role);
    }

    @Test
    void getAllRoles_ShouldReturnList() {

        Role role = new Role();

        role.setRoleId(UUID.randomUUID());

        when(roleRepository.findAll())
                .thenReturn(
                        java.util.List.of(role));

        assertEquals(
                1,
                service.getAllRoles().size());
    }
}