package com.semiconductor.backend.serviceimpl;


import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateNotificationRequestDto;
import com.semiconductor.backend.dto.request.UpdateNotificationRequestDto;
import com.semiconductor.backend.dto.response.NotificationResponseDto;
import com.semiconductor.backend.dto.response.RealtimeEventResponseDto;
import com.semiconductor.backend.entity.Notification;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.NotificationRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.NotificationService;
import com.semiconductor.backend.service.RealtimeSocketRegistry;

@Service
public class NotificationServiceImpl
        implements NotificationService {

    private final NotificationRepository repository;
    private final UserRepository userRepository;
    private final RealtimeSocketRegistry realtimeSocketRegistry;

    public NotificationServiceImpl(
            NotificationRepository repository,
            UserRepository userRepository,
            RealtimeSocketRegistry realtimeSocketRegistry) {

        this.repository = repository;
        this.userRepository = userRepository;
        this.realtimeSocketRegistry = realtimeSocketRegistry;
    }

    @Override
    public NotificationResponseDto createNotification(
            CreateNotificationRequestDto request) {

        User user =
                userRepository.findById(
                        request.getUserId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"));

        Notification notification =
                new Notification();

        notification.setUser(user);
        notification.setTitle(request.getTitle());
        notification.setDescription(request.getDescription());
        notification.setNotificationType(
                request.getNotificationType());
        notification.setIsRead(false);

        Notification saved = repository.save(notification);
        broadcastNotification(saved);
        return mapToResponse(saved);
    }

    @Override
    public NotificationResponseDto getNotificationById(
            UUID notificationId) {

        return mapToResponse(
                repository.findById(notificationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Notification not found")));
    }

    @Override
    public List<NotificationResponseDto>
            getAllNotifications() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public NotificationResponseDto updateNotification(
            UUID notificationId,
            UpdateNotificationRequestDto request) {

        Notification notification =
                repository.findById(notificationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Notification not found"));

        if (request.getTitle() != null) {
            notification.setTitle(request.getTitle());
        }

        if (request.getDescription() != null) {
            notification.setDescription(
                    request.getDescription());
        }

        if (request.getNotificationType() != null) {
            notification.setNotificationType(
                    request.getNotificationType());
        }

        if (request.getIsRead() != null) {
            notification.setIsRead(
                    request.getIsRead());
        }

        return mapToResponse(
                repository.save(notification));
    }

    @Override
    public void deleteNotification(
            UUID notificationId) {

        Notification notification =
                repository.findById(notificationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Notification not found"));

        repository.delete(notification);
    }

    @Override
    public List<NotificationResponseDto> getNotificationsByUser(UUID userId) {
        return repository.findByUserUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public NotificationResponseDto markAsRead(UUID notificationId) {
        Notification notification = repository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        notification.setIsRead(true);
        return mapToResponse(repository.save(notification));
    }

    @Override
    public Page<NotificationResponseDto> getPagedNotifications(Pageable pageable) {
        return repository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<NotificationResponseDto> getPagedNotificationsByUser(UUID userId, Pageable pageable) {
        return repository.findByUserUserId(userId, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public NotificationResponseDto markAsReadForUser(UUID notificationId, UUID userId) {
        Notification notification = repository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        if (!notification.getUser().getUserId().equals(userId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Notification does not belong to the current user");
        }

        notification.setIsRead(true);
        return mapToResponse(repository.save(notification));
    }

    private NotificationResponseDto mapToResponse(
            Notification notification) {

        NotificationResponseDto dto =
                new NotificationResponseDto();

        dto.setNotificationId(
                notification.getNotificationId());

        dto.setUserId(
                notification.getUser()
                        .getUserId());

        dto.setUserName(
                notification.getUser()
                        .getFullName());

        dto.setTitle(
                notification.getTitle());

        dto.setDescription(
                notification.getDescription());

        dto.setNotificationType(
                notification.getNotificationType());

        dto.setIsRead(
                notification.getIsRead());

        dto.setCreatedAt(
                notification.getCreatedAt());

        return dto;
    }

    private void broadcastNotification(Notification notification) {
        if (notification.getUser() == null || notification.getUser().getUserId() == null) {
            return;
        }

        RealtimeEventResponseDto event = new RealtimeEventResponseDto();
        event.setEventType("notification");
        event.setUserId(notification.getUser().getUserId());
        event.setNotificationId(notification.getNotificationId());
        event.setTitle(notification.getTitle());
        event.setDescription(notification.getDescription());
        event.setCreatedAt(notification.getCreatedAt());
        realtimeSocketRegistry.publishToUser(notification.getUser().getUserId(), event);
    }
}


