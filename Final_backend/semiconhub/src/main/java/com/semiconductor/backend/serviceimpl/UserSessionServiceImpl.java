package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateUserSessionRequestDto;
import com.semiconductor.backend.dto.request.UpdateUserSessionRequestDto;
import com.semiconductor.backend.dto.response.UserSessionResponseDto;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.entity.UserSession;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.repository.UserSessionRepository;
import com.semiconductor.backend.service.UserSessionService;

@Service
@Transactional
public class UserSessionServiceImpl implements UserSessionService {

    private final UserSessionRepository repository;
    private final UserRepository userRepository;

    public UserSessionServiceImpl(
            UserSessionRepository repository,
            UserRepository userRepository) {

        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Override
    public UserSessionResponseDto createUserSession(
            CreateUserSessionRequestDto request) {

        User user =
                userRepository.findById(
                        request.getUserId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"));

        UserSession session =
                new UserSession();

        session.setUser(user);
        session.setLoginTime(request.getLoginTime());
        session.setLogoutTime(request.getLogoutTime());
        session.setIpAddress(request.getIpAddress());

        return mapToResponse(
                repository.save(session));
    }

    @Override
    public UserSessionResponseDto getUserSessionById(
            UUID sessionId) {

        return mapToResponse(
                repository.findById(sessionId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Session not found")));
    }

    @Override
    public List<UserSessionResponseDto> getAllUserSessions() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserSessionResponseDto updateUserSession(
            UUID sessionId,
            UpdateUserSessionRequestDto request) {

        UserSession session =
                repository.findById(sessionId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Session not found"));

        if (request.getLogoutTime() != null) {
            session.setLogoutTime(request.getLogoutTime());
        }

        if (request.getIpAddress() != null) {
            session.setIpAddress(request.getIpAddress());
        }

        return mapToResponse(
                repository.save(session));
    }

    @Override
    public void deleteUserSession(UUID sessionId) {

        // ✅ FIX: prevent silent delete
        if (!repository.existsById(sessionId)) {
            throw new ResourceNotFoundException("Session not found");
        }

        repository.deleteById(sessionId);
    }

    private UserSessionResponseDto mapToResponse(
            UserSession session) {

        UserSessionResponseDto dto =
                new UserSessionResponseDto();

        dto.setSessionId(session.getSessionId());
        dto.setUserId(session.getUser().getUserId());
        dto.setUserName(session.getUser().getFullName());
        dto.setLoginTime(session.getLoginTime());
        dto.setLogoutTime(session.getLogoutTime());
        dto.setIpAddress(session.getIpAddress());

        return dto;
    }
}