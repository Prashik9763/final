package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateUserSessionRequestDto;
import com.semiconductor.backend.dto.request.UpdateUserSessionRequestDto;
import com.semiconductor.backend.dto.response.UserSessionResponseDto;
import com.semiconductor.backend.service.UserSessionService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/user-sessions")
@SecurityRequirement(name = "bearerAuth")
public class UserSessionController {

    private final UserSessionService service;

    public UserSessionController(
            UserSessionService service) {

        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserSessionResponseDto>>
            createUserSession(
                    @Valid
                    @RequestBody CreateUserSessionRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Session created successfully",
                        service.createUserSession(request)));
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<UserSessionResponseDto>>
            getUserSessionById(
                    @PathVariable UUID sessionId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Session fetched successfully",
                        service.getUserSessionById(sessionId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserSessionResponseDto>>>
            getAllUserSessions() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Sessions fetched successfully",
                        service.getAllUserSessions()));
    }

    @PutMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<UserSessionResponseDto>>
            updateUserSession(
                    @PathVariable UUID sessionId,
                    @Valid
                    @RequestBody UpdateUserSessionRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Session updated successfully",
                        service.updateUserSession(
                                sessionId,
                                request)));
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<String>>
            deleteUserSession(
                    @PathVariable UUID sessionId) {

        service.deleteUserSession(sessionId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Session deleted successfully",
                        "SUCCESS"));
    }
}

