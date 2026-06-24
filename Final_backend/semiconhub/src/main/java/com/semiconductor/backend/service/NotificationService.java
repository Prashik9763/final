package com.semiconductor.backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.dto.request.CreateNotificationRequestDto;
import com.semiconductor.backend.dto.request.UpdateNotificationRequestDto;
import com.semiconductor.backend.dto.response.NotificationResponseDto;

public interface NotificationService {

    NotificationResponseDto createNotification(
            CreateNotificationRequestDto request);

    NotificationResponseDto getNotificationById(
            UUID notificationId);

    List<NotificationResponseDto>
            getAllNotifications();

    NotificationResponseDto updateNotification(
            UUID notificationId,
            UpdateNotificationRequestDto request);

    void deleteNotification(
            UUID notificationId);

    List<NotificationResponseDto> getNotificationsByUser(UUID userId);

    NotificationResponseDto markAsRead(UUID notificationId);

    Page<NotificationResponseDto> getPagedNotifications(Pageable pageable);

    Page<NotificationResponseDto> getPagedNotificationsByUser(UUID userId, Pageable pageable);

    NotificationResponseDto markAsReadForUser(UUID notificationId, UUID userId);
}


