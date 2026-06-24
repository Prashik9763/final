package com.semiconductor.backend.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.semiconductor.backend.enums.RegistrationDraftStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrationApprovalQueueItemResponseDto {

    private UUID registrationDraftId;
    private String companyName;
    private String companyEmail;
    private String companyType;
    private String adminFullName;
    private String adminRole;
    private String phoneNumber;
    private RegistrationDraftStatus status;
    private LocalDateTime submittedAt;
    private LocalDateTime emailVerifiedAt;
    private UUID finalCompanyId;
    private UUID finalUserId;
}
