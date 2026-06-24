package com.semiconductor.backend.serviceimpl;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.semiconductor.backend.dto.response.UserResponseDto;
import com.semiconductor.backend.service.UserService;

@Service
public class CurrentUserContextService {

    private final UserService userService;

    public CurrentUserContextService(UserService userService) {
        this.userService = userService;
    }

    public boolean isDistributor() {
        return hasRole("DISTRIBUTOR");
    }

    public boolean isBuyer() {
        return hasRole("BUYER");
    }

    public boolean isAdmin() {
        return hasRole("ADMIN");
    }

    public boolean isDesignHouse() {
        return hasRole("DESIGN_HOUSE");
    }

    public boolean isManufacturer() {
        return hasRole("MANUFACTURER");
    }

    public UUID getCurrentCompanyId() {
        UserResponseDto currentUser = getCurrentUser();
        return currentUser != null ? currentUser.getCompanyId() : null;
    }

    public UUID getCurrentUserId() {
        UserResponseDto currentUser = getCurrentUser();
        return currentUser != null ? currentUser.getUserId() : null;
    }

    public UserResponseDto getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            return null;
        }

        return userService.getUserByEmail(authentication.getName());
    }

    public String getCurrentRoleName() {
        UserResponseDto currentUser = getCurrentUser();
        return currentUser != null ? currentUser.getRoleName() : null;
    }

    public boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || role == null || role.isBlank()) {
            return false;
        }

        String expected = "ROLE_" + role.trim().toUpperCase();
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> expected.equalsIgnoreCase(authority.getAuthority()));
    }
}
