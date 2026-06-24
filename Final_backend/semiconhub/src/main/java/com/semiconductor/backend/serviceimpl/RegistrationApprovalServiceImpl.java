package com.semiconductor.backend.serviceimpl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.ApproveRegistrationRequestDto;
import com.semiconductor.backend.dto.request.RejectRegistrationRequestDto;
import com.semiconductor.backend.dto.response.DocumentResponseDto;
import com.semiconductor.backend.dto.response.RegistrationApprovalActionResponseDto;
import com.semiconductor.backend.dto.response.RegistrationApprovalDetailResponseDto;
import com.semiconductor.backend.dto.response.RegistrationApprovalQueueItemResponseDto;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Document;
import com.semiconductor.backend.entity.RegistrationDraft;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.CompanyStatus;
import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.enums.RegistrationDraftStatus;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.enums.UserStatus;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.DocumentRepository;
import com.semiconductor.backend.repository.RegistrationDraftRepository;
import com.semiconductor.backend.repository.RoleRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.RegistrationApprovalService;

@Service
@Transactional
public class RegistrationApprovalServiceImpl implements RegistrationApprovalService {

    private final RegistrationDraftRepository registrationDraftRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;
    private final RoleRepository roleRepository;

    public RegistrationApprovalServiceImpl(
            RegistrationDraftRepository registrationDraftRepository,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            DocumentRepository documentRepository,
            RoleRepository roleRepository) {

        this.registrationDraftRepository = registrationDraftRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.documentRepository = documentRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RegistrationApprovalQueueItemResponseDto> getRegistrationApprovals(
            Pageable pageable,
            RegistrationDraftStatus status,
            String keyword) {

        return registrationDraftRepository
                .findForApprovalQueue(status, keyword, pageable)
                .map(this::mapQueueItem);
    }

    @Override
    @Transactional(readOnly = true)
    public RegistrationApprovalDetailResponseDto getRegistrationApprovalDetail(UUID registrationDraftId) {
        RegistrationDraft draft = getDraft(registrationDraftId);

        RegistrationApprovalDetailResponseDto dto = new RegistrationApprovalDetailResponseDto();
        dto.setRegistrationDraftId(draft.getRegistrationDraftId());
        dto.setCompanyName(draft.getCompanyName());
        dto.setCompanyEmail(draft.getCompanyEmail());
        dto.setCompanyType(draft.getCompanyType() != null ? draft.getCompanyType().name() : null);
        dto.setAdminFullName(draft.getAdminFullName());
        dto.setAdminRole(draft.getAdminRole());
        dto.setPhoneNumber(draft.getPhoneNumber());
        dto.setStatus(draft.getStatus());
        dto.setSubmittedAt(draft.getSubmittedAt());
        dto.setEmailVerifiedAt(draft.getEmailVerifiedAt());
        dto.setFinalCompanyId(draft.getFinalCompanyId());
        dto.setFinalUserId(draft.getFinalUserId());
        dto.setCompanyWebsite(draft.getCompanyWebsite());
        dto.setCompanyCountry(draft.getCompanyCountry());
        dto.setGstNumber(draft.getGstNumber());
        dto.setTermsAccepted(draft.getTermsAccepted());
        dto.setReviewedAt(draft.getReviewedAt());
        dto.setReviewedBy(draft.getReviewedBy());
        dto.setReviewNotes(draft.getReviewNotes());

        Company company = getLinkedCompany(draft);
        User user = getLinkedUser(draft);

        dto.setCompanyStatus(company.getStatus());
        dto.setUserStatus(user.getStatus());
        dto.setDocuments(documentRepository.findByEntityTypeAndEntityId("COMPANY", company.getCompanyId())
                .stream()
                .map(this::mapDocument)
                .toList());

        return dto;
    }

    @Override
    public RegistrationApprovalActionResponseDto approveRegistration(
            UUID registrationDraftId,
            UUID reviewerUserId,
            ApproveRegistrationRequestDto request) {

        RegistrationDraft draft = getPendingDraft(registrationDraftId);
        Company company = getLinkedCompany(draft);
        User user = getLinkedUser(draft);
        LocalDateTime reviewedAt = LocalDateTime.now();

        draft.setStatus(RegistrationDraftStatus.APPROVED);
        draft.setReviewedAt(reviewedAt);
        draft.setReviewedBy(reviewerUserId);
        draft.setReviewNotes(normalizeOptionalNotes(request != null ? request.getReviewNotes() : null));

        company.setStatus(CompanyStatus.ACTIVE);
        user.setRole(resolveApprovedUserRole(draft));
        user.setStatus(UserStatus.ACTIVE);

        registrationDraftRepository.save(draft);
        companyRepository.save(company);
        userRepository.save(user);

        return mapActionResponse(draft, company, user, "Registration approved successfully");
    }

    @Override
    public RegistrationApprovalActionResponseDto rejectRegistration(
            UUID registrationDraftId,
            UUID reviewerUserId,
            RejectRegistrationRequestDto request) {

        RegistrationDraft draft = getPendingDraft(registrationDraftId);
        Company company = getLinkedCompany(draft);
        User user = getLinkedUser(draft);
        LocalDateTime reviewedAt = LocalDateTime.now();
        String reviewNotes = normalizeRequiredNotes(request.getReviewNotes());

        draft.setStatus(RegistrationDraftStatus.REJECTED);
        draft.setReviewedAt(reviewedAt);
        draft.setReviewedBy(reviewerUserId);
        draft.setReviewNotes(reviewNotes);

        company.setStatus(CompanyStatus.INACTIVE);
        user.setStatus(UserStatus.INACTIVE);

        registrationDraftRepository.save(draft);
        companyRepository.save(company);
        userRepository.save(user);

        return mapActionResponse(draft, company, user, "Registration rejected successfully");
    }

    private RegistrationDraft getDraft(UUID registrationDraftId) {
        return registrationDraftRepository.findById(registrationDraftId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration draft not found"));
    }

    private RegistrationDraft getPendingDraft(UUID registrationDraftId) {
        RegistrationDraft draft = getDraft(registrationDraftId);

        if (draft.getStatus() != RegistrationDraftStatus.PENDING_REVIEW) {
            throw new BadRequestException("Only pending registrations can be reviewed");
        }

        return draft;
    }

    private Company getLinkedCompany(RegistrationDraft draft) {
        if (draft.getFinalCompanyId() == null) {
            throw new BadRequestException("Registration draft is missing a linked company");
        }

        return companyRepository.findById(draft.getFinalCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Linked company not found"));
    }

    private User getLinkedUser(RegistrationDraft draft) {
        if (draft.getFinalUserId() == null) {
            throw new BadRequestException("Registration draft is missing a linked user");
        }

        return userRepository.findById(draft.getFinalUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Linked user not found"));
    }

    private RegistrationApprovalQueueItemResponseDto mapQueueItem(RegistrationDraft draft) {
        RegistrationApprovalQueueItemResponseDto dto = new RegistrationApprovalQueueItemResponseDto();
        dto.setRegistrationDraftId(draft.getRegistrationDraftId());
        dto.setCompanyName(draft.getCompanyName());
        dto.setCompanyEmail(draft.getCompanyEmail());
        dto.setCompanyType(draft.getCompanyType() != null ? draft.getCompanyType().name() : null);
        dto.setAdminFullName(draft.getAdminFullName());
        dto.setAdminRole(draft.getAdminRole());
        dto.setPhoneNumber(draft.getPhoneNumber());
        dto.setStatus(draft.getStatus());
        dto.setSubmittedAt(draft.getSubmittedAt());
        dto.setEmailVerifiedAt(draft.getEmailVerifiedAt());
        dto.setFinalCompanyId(draft.getFinalCompanyId());
        dto.setFinalUserId(draft.getFinalUserId());
        return dto;
    }

    private DocumentResponseDto mapDocument(Document document) {
        DocumentResponseDto dto = new DocumentResponseDto();
        dto.setDocumentId(document.getDocumentId());
        dto.setUploadedBy(document.getUploadedBy() != null ? document.getUploadedBy().getUserId() : null);
        dto.setUploadedByName(document.getUploadedBy() != null ? document.getUploadedBy().getFullName() : null);
        dto.setEntityType(document.getEntityType());
        dto.setEntityId(document.getEntityId());
        dto.setDocumentName(document.getDocumentName());
        dto.setFilePath(document.getFilePath());
        dto.setUploadedAt(document.getUploadedAt());
        return dto;
    }

    private RegistrationApprovalActionResponseDto mapActionResponse(
            RegistrationDraft draft,
            Company company,
            User user,
            String message) {

        RegistrationApprovalActionResponseDto dto = new RegistrationApprovalActionResponseDto();
        dto.setRegistrationDraftId(draft.getRegistrationDraftId());
        dto.setRegistrationStatus(draft.getStatus());
        dto.setCompanyId(company.getCompanyId());
        dto.setCompanyStatus(company.getStatus());
        dto.setUserId(user.getUserId());
        dto.setUserStatus(user.getStatus());
        dto.setReviewedAt(draft.getReviewedAt());
        dto.setReviewedBy(draft.getReviewedBy());
        dto.setReviewNotes(draft.getReviewNotes());
        dto.setMessage(message);
        return dto;
    }

    private String normalizeOptionalNotes(String reviewNotes) {
        if (reviewNotes == null) {
            return null;
        }

        String trimmed = reviewNotes.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeRequiredNotes(String reviewNotes) {
        String trimmed = normalizeOptionalNotes(reviewNotes);
        if (trimmed == null) {
            throw new BadRequestException("Review notes are required for rejection");
        }
        return trimmed;
    }

    private Role resolveApprovedUserRole(RegistrationDraft draft) {
        CompanyType companyType = draft.getCompanyType();
        String roleName = switch (companyType) {
            case BUYER -> "BUYER";
            case MANUFACTURER -> "MANUFACTURER";
            case DISTRIBUTOR -> "DISTRIBUTOR";
            case DESIGN -> "DESIGN_HOUSE";
        };

        return roleRepository.findByRoleName(roleName)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setRoleName(roleName);
                    role.setStatus(Status.ACTIVE);
                    role.setRoleDescription(roleName + " access");
                    return roleRepository.save(role);
                });
    }
}
