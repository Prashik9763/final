

package com.semiconductor.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.Role;

public interface RoleRepository
        extends JpaRepository<Role, UUID> {

    List<Role> findAllByRoleNameIgnoreCase(
            String roleName);

    default Optional<Role> findByRoleName(
            String roleName) {
        if (roleName == null || roleName.isBlank()) {
            return Optional.empty();
        }
        return findAllByRoleNameIgnoreCase(roleName).stream().findFirst();
    }

    boolean existsByRoleName(
            String roleName);
}
