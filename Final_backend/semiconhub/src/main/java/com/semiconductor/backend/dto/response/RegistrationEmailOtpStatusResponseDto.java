package com.semiconductor.backend.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationEmailOtpStatusResponseDto {
    private UUID registrationDraftId;
    private String email;
    private boolean emailOtpSent;
    private boolean emailVerified;
    private LocalDateTime emailOtpExpiresAt;
    private LocalDateTime emailVerifiedAt;
    private String message;
}
