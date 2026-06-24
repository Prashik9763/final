
package com.semiconductor.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateUserRequestDto;
import com.semiconductor.backend.dto.request.UpdateUserRequestDto;
import com.semiconductor.backend.dto.request.ChangePasswordRequestDto;
import com.semiconductor.backend.dto.response.UserResponseDto;
import com.semiconductor.backend.service.RoleService;
import com.semiconductor.backend.service.NotificationPreferenceService;
import com.semiconductor.backend.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/users")
@SecurityRequirement(name = "bearerAuth")

public class UserController {

    private final UserService userService;
    private final RoleService roleService;
    private final NotificationPreferenceService notificationPreferenceService;

    public UserController(
            UserService userService,
            RoleService roleService,
            NotificationPreferenceService notificationPreferenceService) {

        this.userService = userService;
        this.roleService = roleService;
        this.notificationPreferenceService = notificationPreferenceService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANUFACTURER','DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<UserResponseDto>>
            createUser(
                    Authentication authentication,
                    @Valid
                    @RequestBody
                    CreateUserRequestDto request) {

        enforceCompanyUserManagementAccess(
                authentication,
                request.getCompanyId(),
                request.getRoleId());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "User created successfully",
                        userService.createUser(
                                request)));
    }
    

    @PutMapping("/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','MANUFACTURER','DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<UserResponseDto>>
            updateUser(
                    Authentication authentication,
                    @PathVariable UUID userId,
                    @Valid
                    @RequestBody
                    UpdateUserRequestDto request) {

        UserResponseDto targetUser =
                userService.getUserById(userId);

        UserResponseDto actor =
                userService.getUserByEmail(
                        authentication.getName());

        if (actor.getUserId().equals(userId)) {
            throw new BadRequestException(
                    "Use the profile settings page to update your own account");
        }

        enforceCompanyUserManagementAccess(
                authentication,
                request.getCompanyId() != null
                        ? request.getCompanyId()
                        : targetUser.getCompanyId(),
                request.getRoleId() != null
                        ? request.getRoleId()
                        : targetUser.getRoleId());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "User updated successfully",
                        userService.updateUser(
                                userId,
                                request)));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponseDto>>
            updateCurrentUser(
                    Authentication authentication,
                    @Valid
                    @RequestBody
                    UpdateUserRequestDto request) {

        UserResponseDto actor =
                userService.getUserByEmail(
                        authentication.getName());

        UpdateUserRequestDto profileUpdate =
                new UpdateUserRequestDto();
        profileUpdate.setFullName(request.getFullName());
        profileUpdate.setEmail(request.getEmail());
        profileUpdate.setPhoneNumber(request.getPhoneNumber());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Current user updated successfully",
                        userService.updateUser(
                                actor.getUserId(),
                                profileUpdate)));
    }

    @PutMapping("/{userId}/change-password")
    public ResponseEntity<ApiResponse<Void>>
            changePassword(
                    @PathVariable UUID userId,
                    @Valid
                    @RequestBody
                    ChangePasswordRequestDto request) {

        userService.changePassword(userId, request);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Password changed successfully",
                        null));
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','MANUFACTURER','DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<String>>
            deleteUser(
                    Authentication authentication,
                    @PathVariable UUID userId) {

        UserResponseDto targetUser =
                userService.getUserById(userId);

        enforceCompanyUserManagementAccess(
                authentication,
                targetUser.getCompanyId(),
                targetUser.getRoleId());

        userService.deleteUser(userId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "User deleted successfully",
                        null));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponseDto>>
            getUserById(
                    @PathVariable UUID userId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "User fetched successfully",
                        userService.getUserById(
                                userId)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponseDto>>>
            getAllUsers() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Users fetched successfully",
                        userService.getAllUsers()));
    }

    @GetMapping("/paged")
    @PreAuthorize("hasAnyRole('ADMIN','MANUFACTURER','DESIGN_HOUSE')")
    public ResponseEntity<ApiResponse<Page<UserResponseDto>>>
            getPagedUsers(
                    Authentication authentication,
                    Pageable pageable,
                    @RequestParam(required = false) UUID companyId,
                    @RequestParam(required = false) String roleName) {

        enforceCompanyUserLookupAccess(
                authentication,
                companyId,
                roleName);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Paged users fetched successfully",
                        userService.getPagedUsers(pageable, companyId, roleName)));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponseDto>> getCurrentUser(
            org.springframework.security.core.Authentication authentication) {
        
        String email = authentication.getName();
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Current user fetched successfully",
                        userService.getUserByEmail(email)));
    }

    @GetMapping("/me/notification-preferences")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>>
            getCurrentUserNotificationPreferences(
                    Authentication authentication) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Notification preferences fetched successfully",
                        notificationPreferenceService.getCurrentUserPreferences(
                                authentication.getName())));
    }

    @PutMapping("/me/notification-preferences")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>>
            updateCurrentUserNotificationPreferences(
                    Authentication authentication,
                    @RequestBody java.util.Map<String, Object> preferences) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Notification preferences updated successfully",
                        notificationPreferenceService.saveCurrentUserPreferences(
                                authentication.getName(),
                                preferences)));
    }

    private void enforceCompanyUserManagementAccess(
            Authentication authentication,
            UUID companyId,
            UUID roleId) {

        UserResponseDto actor =
                userService.getUserByEmail(
                        authentication.getName());

        if (isAdmin(actor)) {
            return;
        }

        ensureScopedCompany(
                actor,
                companyId);

        if (roleId != null) {
            String roleName =
                    roleService.getRoleById(roleId)
                            .getRoleName();

            if (!isRoleAllowedForActor(actor, roleName)) {
                throw new AccessDeniedException(
                        "User management is limited to roles for the current company type");
            }
        }
    }

    private void enforceCompanyUserLookupAccess(
            Authentication authentication,
            UUID companyId,
            String roleName) {

        UserResponseDto actor =
                userService.getUserByEmail(
                        authentication.getName());

        if (isAdmin(actor)) {
            return;
        }

        ensureScopedCompany(
                actor,
                companyId);

        if (roleName != null
                && !isRoleAllowedForActor(actor, roleName)) {
            throw new AccessDeniedException(
                    "User lookup is limited to roles for the current company type");
        }
    }

    private void ensureScopedCompany(
            UserResponseDto actor,
            UUID companyId) {

        if (!isCompanyWorkspaceRole(actor)) {
            throw new AccessDeniedException(
                    "User does not have access to company user management endpoints");
        }

        if (companyId == null
                || !companyId.equals(actor.getCompanyId())) {
            throw new AccessDeniedException(
                    "Company user management access is limited to the current company");
        }
    }

    private boolean isAdmin(
            UserResponseDto actor) {

        return "ADMIN".equalsIgnoreCase(
                actor.getRoleName());
    }

    private boolean isCompanyWorkspaceRole(
            UserResponseDto actor) {

        String roleName =
                actor.getRoleName() == null
                        ? ""
                        : actor.getRoleName().toUpperCase();

        return "MANUFACTURER".equals(roleName)
                || "DESIGN_HOUSE".equals(roleName);
    }

    private boolean isRoleAllowedForActor(
            UserResponseDto actor,
            String roleName) {

        String normalized =
                roleName == null ? "" : roleName.toUpperCase();
        String actorRole =
                actor.getRoleName() == null
                        ? ""
                        : actor.getRoleName().toUpperCase();

        if ("MANUFACTURER".equals(actorRole)) {
            return normalized.contains("MANUFACTURER")
                    || normalized.contains("PRODUCTION")
                    || normalized.contains("QUALITY")
                    || normalized.contains("SALES")
                    || normalized.contains("DEPARTMENT");
        }

        if ("DESIGN_HOUSE".equals(actorRole)) {
            return normalized.contains("DESIGN")
                || normalized.contains("PROJECT");
        }

        return false;
    }
}
