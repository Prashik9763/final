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

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateNotificationRequestDto;
import com.semiconductor.backend.dto.request.UpdateNotificationRequestDto;
import com.semiconductor.backend.dto.response.NotificationResponseDto;
import com.semiconductor.backend.entity.Notification;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.NotificationRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.serviceimpl.NotificationServiceImpl;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository repository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationServiceImpl service;

    @Test
    void createNotification_ShouldReturnResponse() {

        UUID userId = UUID.randomUUID();

        CreateNotificationRequestDto request =
                new CreateNotificationRequestDto();

        request.setUserId(userId);
        request.setTitle("New RFQ");
        request.setDescription("RFQ Created");
        request.setNotificationType("INFO");

        User user = new User();
        user.setUserId(userId);
        user.setFullName("Admin");

        Notification notification =
                new Notification();

        notification.setNotificationId(
                UUID.randomUUID());

        notification.setUser(user);
        notification.setTitle("New RFQ");
        notification.setDescription("RFQ Created");
        notification.setNotificationType("INFO");
        notification.setIsRead(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(repository.save(any(Notification.class)))
                .thenReturn(notification);

        NotificationResponseDto response =
                service.createNotification(request);

        assertNotNull(response);

        assertEquals(
                "New RFQ",
                response.getTitle());

        assertFalse(
                response.getIsRead());

        verify(repository)
                .save(any(Notification.class));
    }

    @Test
    void createNotification_WhenUserNotFound_ShouldThrowException() {

        UUID userId = UUID.randomUUID();

        CreateNotificationRequestDto request =
                new CreateNotificationRequestDto();

        request.setUserId(userId);

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createNotification(request));
    }

    @Test
    void getNotificationById_ShouldReturnResponse() {

        UUID notificationId = UUID.randomUUID();

        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setFullName("Admin");

        Notification notification =
                new Notification();

        notification.setNotificationId(notificationId);
        notification.setUser(user);

        when(repository.findById(notificationId))
                .thenReturn(Optional.of(notification));

        NotificationResponseDto response =
                service.getNotificationById(
                        notificationId);

        assertNotNull(response);

        assertEquals(
                notificationId,
                response.getNotificationId());
    }

    @Test
    void getNotificationById_WhenNotFound_ShouldThrowException() {

        UUID notificationId = UUID.randomUUID();

        when(repository.findById(notificationId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getNotificationById(
                        notificationId));
    }

    @Test
    void updateNotification_ShouldUpdateFields() {

        UUID notificationId = UUID.randomUUID();

        User user = new User();
        user.setUserId(UUID.randomUUID());

        Notification notification =
                new Notification();

        notification.setNotificationId(notificationId);
        notification.setUser(user);
        notification.setTitle("Old");

        UpdateNotificationRequestDto request =
                new UpdateNotificationRequestDto();

        request.setTitle("New");
        request.setDescription("Updated");
        request.setNotificationType("SUCCESS");
        request.setIsRead(true);

        when(repository.findById(notificationId))
                .thenReturn(Optional.of(notification));

        when(repository.save(any(Notification.class)))
                .thenReturn(notification);

        NotificationResponseDto response =
                service.updateNotification(
                        notificationId,
                        request);

        assertEquals(
                "New",
                response.getTitle());

        assertTrue(
                response.getIsRead());
    }

    @Test
    void deleteNotification_ShouldCallRepository() {

        UUID notificationId = UUID.randomUUID();
        Notification notification = new Notification();
        notification.setNotificationId(notificationId);

        when(repository.findById(notificationId))
                .thenReturn(Optional.of(notification));

        service.deleteNotification(notificationId);

        verify(repository)
                .delete(notification);
    }

    @Test
    void getAllNotifications_ShouldReturnList() {

        User user = new User();
        user.setUserId(UUID.randomUUID());

        Notification notification =
                new Notification();

        notification.setNotificationId(
                UUID.randomUUID());

        notification.setUser(user);

        when(repository.findAll())
                .thenReturn(
                        java.util.List.of(notification));

        assertEquals(
                1,
                service.getAllNotifications().size());
    }
}