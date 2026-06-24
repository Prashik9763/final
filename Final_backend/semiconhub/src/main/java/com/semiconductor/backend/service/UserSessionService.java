package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import com.semiconductor.backend.dto.request.CreateUserSessionRequestDto;
import com.semiconductor.backend.dto.request.UpdateUserSessionRequestDto;
import com.semiconductor.backend.dto.response.UserSessionResponseDto;

public interface UserSessionService {

    UserSessionResponseDto createUserSession(
            CreateUserSessionRequestDto request);

    UserSessionResponseDto getUserSessionById(
            UUID sessionId);

    List<UserSessionResponseDto> getAllUserSessions();

    UserSessionResponseDto updateUserSession(
            UUID sessionId,
            UpdateUserSessionRequestDto request);

    void deleteUserSession(
            UUID sessionId);
}

