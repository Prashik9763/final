package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateUserSessionRequestDto;
import com.semiconductor.backend.dto.request.UpdateUserSessionRequestDto;
import com.semiconductor.backend.dto.response.UserSessionResponseDto;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.entity.UserSession;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.repository.UserSessionRepository;

@ExtendWith(MockitoExtension.class)
class UserSessionServiceImplTest {

    @Mock
    private UserSessionRepository repository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserSessionServiceImpl service;

    @Test
    void createUserSession_ShouldReturnResponse() {

        UUID userId = UUID.randomUUID();

        CreateUserSessionRequestDto request =
                new CreateUserSessionRequestDto();

        request.setUserId(userId);
        request.setLoginTime(LocalDateTime.now());
        request.setIpAddress("127.0.0.1");

        User user = new User();
        user.setUserId(userId);
        user.setFullName("Admin");

        UserSession session = new UserSession();

        session.setSessionId(UUID.randomUUID());
        session.setUser(user);
        session.setLoginTime(request.getLoginTime());
        session.setIpAddress("127.0.0.1");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(repository.save(any(UserSession.class)))
                .thenReturn(session);

        UserSessionResponseDto response =
                service.createUserSession(request);

        assertNotNull(response);

        assertEquals(
                "127.0.0.1",
                response.getIpAddress());
    }

    @Test
    void createUserSession_WhenUserNotFound_ShouldThrowException() {

        UUID userId = UUID.randomUUID();

        CreateUserSessionRequestDto request =
                new CreateUserSessionRequestDto();

        request.setUserId(userId);

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createUserSession(request));
    }

    @Test
    void getUserSessionById_ShouldReturnResponse() {

        UUID sessionId = UUID.randomUUID();

        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setFullName("Admin");

        UserSession session =
                new UserSession();

        session.setSessionId(sessionId);
        session.setUser(user);

        when(repository.findById(sessionId))
                .thenReturn(Optional.of(session));

        UserSessionResponseDto response =
                service.getUserSessionById(sessionId);

        assertNotNull(response);

        assertEquals(
                sessionId,
                response.getSessionId());
    }

    @Test
    void getUserSessionById_WhenNotFound_ShouldThrowException() {

        UUID sessionId = UUID.randomUUID();

        when(repository.findById(sessionId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getUserSessionById(sessionId));
    }

    @Test
    void updateUserSession_ShouldUpdateFields() {

        UUID sessionId = UUID.randomUUID();

        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setFullName("Admin");

        UserSession session =
                new UserSession();

        session.setSessionId(sessionId);
        session.setUser(user);

        UpdateUserSessionRequestDto request =
                new UpdateUserSessionRequestDto();

        request.setLogoutTime(
                LocalDateTime.now());

        request.setIpAddress(
                "192.168.1.10");

        session.setLogoutTime(
                request.getLogoutTime());

        session.setIpAddress(
                request.getIpAddress());

        when(repository.findById(sessionId))
                .thenReturn(Optional.of(session));

        when(repository.save(any(UserSession.class)))
                .thenReturn(session);

        UserSessionResponseDto response =
                service.updateUserSession(
                        sessionId,
                        request);

        assertEquals(
                "192.168.1.10",
                response.getIpAddress());
    }

    @Test
    void deleteUserSession_ShouldCallRepository() {

        UUID sessionId = UUID.randomUUID();

        when(repository.existsById(sessionId))
                .thenReturn(true);

        service.deleteUserSession(sessionId);

        verify(repository)
                .deleteById(sessionId);
    }

    @Test
    void deleteUserSession_WhenSessionNotFound_ShouldThrowException() {

        UUID sessionId = UUID.randomUUID();

        when(repository.existsById(sessionId))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteUserSession(sessionId));
    }

    @Test
    void getAllUserSessions_ShouldReturnList() {

        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setFullName("Admin");

        UserSession session =
                new UserSession();

        session.setSessionId(UUID.randomUUID());
        session.setUser(user);

        when(repository.findAll())
                .thenReturn(List.of(session));

        List<UserSessionResponseDto> result =
                service.getAllUserSessions();

        assertEquals(
                1,
                result.size());
    }
}