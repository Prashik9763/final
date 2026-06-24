package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.RoleRepository;
import com.semiconductor.backend.service.RoleService;

import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateRoleRequestDto;
import com.semiconductor.backend.dto.request.UpdateRoleRequestDto;
import com.semiconductor.backend.dto.response.RoleResponseDto;
import com.semiconductor.backend.entity.Role;

@Service
@Transactional
public class RoleServiceImpl
        implements RoleService {

    private final RoleRepository roleRepository;

    public RoleServiceImpl(
            RoleRepository roleRepository) {

        this.roleRepository = roleRepository;
    }

    @Override
    public RoleResponseDto createRole(
            CreateRoleRequestDto request) {

        if (roleRepository.existsByRoleName(
                request.getRoleName())) {

            throw new BadRequestException(
                    "Role already exists");
        }

        Role role = new Role();

        role.setRoleName(
                request.getRoleName());

        role.setRoleDescription(
                request.getRoleDescription());
        role.setStatus(Status.ACTIVE);

        Role savedRole =
                roleRepository.save(role);

        return mapToResponse(savedRole);
    }

    @Override
    public RoleResponseDto updateRole(
            UUID roleId,
            UpdateRoleRequestDto request) {

        Role role =
                roleRepository.findById(roleId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Role not found"));

        if (request.getRoleName() != null) {

            if (!request.getRoleName()
                    .equalsIgnoreCase(
                            role.getRoleName())
                    &&
                    roleRepository.existsByRoleName(
                            request.getRoleName())) {

                throw new BadRequestException(
                        "Role already exists");
            }

            role.setRoleName(
                    request.getRoleName());
        }
        
       

        if (request.getRoleDescription() != null) {

            role.setRoleDescription(
                    request.getRoleDescription());
        }
        
        if (request.getStatus() != null) {

            role.setStatus(
                    request.getStatus());
        }

        Role updatedRole =
                roleRepository.save(role);

        return mapToResponse(updatedRole);
    }
    

@Override
public void deleteRole(
        UUID roleId) {

    Role role =
            roleRepository.findById(roleId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Role not found"));

    role.setStatus(
            Status.INACTIVE);

    roleRepository.save(role);
}


    @Override
    public RoleResponseDto getRoleById(
            UUID roleId) {

        Role role =
                roleRepository.findById(roleId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Role not found"));

        return mapToResponse(role);
    }

    @Override
    public List<RoleResponseDto> getAllRoles() {

        return roleRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private RoleResponseDto mapToResponse(
            Role role) {

        RoleResponseDto dto =
                new RoleResponseDto();

        dto.setRoleId(
                role.getRoleId());

        dto.setRoleName(
                role.getRoleName());

        dto.setRoleDescription(
                role.getRoleDescription());

        return dto;
    }
}


