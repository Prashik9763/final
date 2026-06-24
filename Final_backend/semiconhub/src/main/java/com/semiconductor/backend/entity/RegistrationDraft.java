package com.semiconductor.backend.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.enums.RegistrationDraftStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "registration_drafts")
public class RegistrationDraft extends BaseEntity {

    @Id
    @GeneratedValue
    @Column(name = "registration_draft_id")
    private UUID registrationDraftId;

    @Column(name = "company_name")
    private String companyName;

    @Enumerated(EnumType.STRING)
    @Column(name = "company_type")
    private CompanyType companyType;

    @Column(name = "company_email")
    private String companyEmail;

    @Column(name = "company_website")
    private String companyWebsite;

    @Column(name = "company_country")
    private String companyCountry;

    @Column(name = "gst_number")
    private String gstNumber;

    @Column(name = "admin_full_name")
    private String adminFullName;

    @Column(name = "admin_role")
    private String adminRole;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "email_otp_code")
    private String emailOtpCode;

    @Column(name = "email_otp_expires_at")
    private LocalDateTime emailOtpExpiresAt;

    @Column(name = "email_verified_at")
    private LocalDateTime emailVerifiedAt;

    @Column(name = "terms_accepted")
    private Boolean termsAccepted;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RegistrationDraftStatus status;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "review_notes")
    private String reviewNotes;

    @Column(name = "reviewed_by")
    private UUID reviewedBy;

    @Column(name = "final_company_id")
    private UUID finalCompanyId;

    @Column(name = "final_user_id")
    private UUID finalUserId;
}
