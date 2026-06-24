package com.semiconductor.backend.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.semiconductor.backend.enums.CompanyStatus;
import com.semiconductor.backend.enums.RegistrationDraftStatus;
import com.semiconductor.backend.enums.UserStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrationApprovalDetailResponseDto {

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
    private String companyWebsite;
    private String companyCountry;
    private String gstNumber;
    private Boolean termsAccepted;
    private LocalDateTime reviewedAt;
    private UUID reviewedBy;
    private String reviewNotes;
    private CompanyStatus companyStatus;
    private UserStatus userStatus;
    private List<DocumentResponseDto> documents;
}
