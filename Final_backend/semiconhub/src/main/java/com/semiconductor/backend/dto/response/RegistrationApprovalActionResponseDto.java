package com.semiconductor.backend.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.semiconductor.backend.enums.CompanyStatus;
import com.semiconductor.backend.enums.RegistrationDraftStatus;
import com.semiconductor.backend.enums.UserStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrationApprovalActionResponseDto {

    private UUID registrationDraftId;
    private RegistrationDraftStatus registrationStatus;
    private UUID companyId;
    private CompanyStatus companyStatus;
    private UUID userId;
    private UserStatus userStatus;
    private LocalDateTime reviewedAt;
    private UUID reviewedBy;
    private String reviewNotes;
    private String message;
}
