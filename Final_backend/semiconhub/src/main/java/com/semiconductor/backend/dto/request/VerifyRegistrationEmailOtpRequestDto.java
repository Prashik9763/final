package com.semiconductor.backend.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyRegistrationEmailOtpRequestDto {

    @NotNull(message = "Registration draft is required")
    private UUID registrationDraftId;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Email OTP is required")
    private String otp;
}
