package com.semiconductor.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateNotificationRequestDto;
import com.semiconductor.backend.dto.request.UpdateNotificationRequestDto;
import com.semiconductor.backend.dto.response.NotificationResponseDto;
import com.semiconductor.backend.service.NotificationService;
import com.semiconductor.backend.service.UserService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/notifications")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationService service;
    private final UserService userService;

    public NotificationController(
            NotificationService service,
            UserService userService) {

        this.service = service;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<NotificationResponseDto>>
            createNotification(
                    @Valid
            		@RequestBody
                    
                    CreateNotificationRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Notification created successfully",
                        service.createNotification(request)));
    }

    @GetMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<NotificationResponseDto>>
            getNotificationById(
                    Authentication authentication,
                    @PathVariable UUID notificationId) {

        UUID currentUserId =
                userService.getUserByEmail(
                        authentication.getName())
                        .getUserId();

        if (!service.getNotificationsByUser(currentUserId)
                .stream()
                .anyMatch(notification ->
                        notification.getNotificationId().equals(notificationId))) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Notification does not belong to the current user");
        }

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Notification fetched successfully",
                        service.getNotificationById(
                                notificationId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponseDto>>>
            getAllNotifications(
                    Authentication authentication) {

        UUID currentUserId =
                userService.getUserByEmail(
                        authentication.getName())
                        .getUserId();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Notifications fetched successfully",
                        service.getNotificationsByUser(
                                currentUserId)));
    }

    @PutMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<NotificationResponseDto>>
            updateNotification(
            		@Valid
                    @PathVariable UUID notificationId,
                    @RequestBody
                    UpdateNotificationRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Notification updated successfully",
                        service.updateNotification(
                                notificationId,
                                request)));
    }

    
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<Object>>
            deleteNotification(
                    Authentication authentication,
                    @PathVariable UUID notificationId) {

    	UUID currentUserId =
                userService.getUserByEmail(
                        authentication.getName())
                        .getUserId();

        if (!service.getNotificationsByUser(currentUserId)
                .stream()
                .anyMatch(notification ->
                        notification.getNotificationId().equals(notificationId))) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Notification does not belong to the current user");
        }

    	service.deleteNotification(
                notificationId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Notification deleted successfully",
                        null));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<NotificationResponseDto>>>
            getNotificationsByUser(@PathVariable UUID userId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "User notifications fetched successfully",
                        service.getNotificationsByUser(userId)));
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationResponseDto>>
            markAsRead(
                    Authentication authentication,
                    @PathVariable UUID notificationId) {

        UUID currentUserId =
                userService.getUserByEmail(
                        authentication.getName())
                        .getUserId();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Notification marked as read successfully",
                        service.markAsReadForUser(notificationId, currentUserId)));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<NotificationResponseDto>>>
            getPagedNotifications(
                    Authentication authentication,
                    Pageable pageable) {

        UUID currentUserId =
                userService.getUserByEmail(
                        authentication.getName())
                        .getUserId();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Paged notifications fetched successfully",
                        service.getPagedNotificationsByUser(currentUserId, pageable)));
    }
}


