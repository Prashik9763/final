
package com.semiconductor.backend.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.Permission;

public interface PermissionRepository
        extends JpaRepository<Permission, UUID> {

    Optional<Permission> findByPermissionName(
            String permissionName);

    boolean existsByPermissionName(
            String permissionName);
    boolean existsByPermissionNameIgnoreCase(
            String permissionName);
}

