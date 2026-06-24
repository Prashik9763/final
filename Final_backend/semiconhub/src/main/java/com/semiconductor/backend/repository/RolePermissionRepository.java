package com.semiconductor.backend.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.Permission;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.RolePermission;

public interface RolePermissionRepository
        extends JpaRepository<RolePermission, UUID> {

    boolean existsByRoleAndPermission(
            Role role,
            Permission permission);
}