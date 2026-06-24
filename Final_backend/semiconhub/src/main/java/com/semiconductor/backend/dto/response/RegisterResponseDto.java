package com.semiconductor.backend.dto.response;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RegisterResponseDto {
    private UUID userId;
    private UUID companyId;
    private UUID registrationDraftId;
    private String email;
    private String registrationStatus;
    private String message;
}
