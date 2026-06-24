package com.semiconductor.backend.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.dto.request.ApproveRegistrationRequestDto;
import com.semiconductor.backend.dto.request.RejectRegistrationRequestDto;
import com.semiconductor.backend.dto.response.RegistrationApprovalActionResponseDto;
import com.semiconductor.backend.dto.response.RegistrationApprovalDetailResponseDto;
import com.semiconductor.backend.dto.response.RegistrationApprovalQueueItemResponseDto;
import com.semiconductor.backend.enums.RegistrationDraftStatus;

public interface RegistrationApprovalService {

    Page<RegistrationApprovalQueueItemResponseDto> getRegistrationApprovals(
            Pageable pageable,
            RegistrationDraftStatus status,
            String keyword);

    RegistrationApprovalDetailResponseDto getRegistrationApprovalDetail(UUID registrationDraftId);

    RegistrationApprovalActionResponseDto approveRegistration(
            UUID registrationDraftId,
            UUID reviewerUserId,
            ApproveRegistrationRequestDto request);

    RegistrationApprovalActionResponseDto rejectRegistration(
            UUID registrationDraftId,
            UUID reviewerUserId,
            RejectRegistrationRequestDto request);
}
