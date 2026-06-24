package com.semiconductor.backend.dto.request;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserSessionRequestDto {

    @NotNull
    private UUID userId;

    @NotNull
    private LocalDateTime loginTime;

    private LocalDateTime logoutTime;

    @NotBlank
    private String ipAddress;
}