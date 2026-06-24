package com.semiconductor.backend.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.ApproveRegistrationRequestDto;
import com.semiconductor.backend.dto.request.RejectRegistrationRequestDto;
import com.semiconductor.backend.dto.response.RegistrationApprovalActionResponseDto;
import com.semiconductor.backend.dto.response.RegistrationApprovalDetailResponseDto;
import com.semiconductor.backend.dto.response.RegistrationApprovalQueueItemResponseDto;
import com.semiconductor.backend.dto.response.UserResponseDto;
import com.semiconductor.backend.enums.RegistrationDraftStatus;
import com.semiconductor.backend.service.RegistrationApprovalService;
import com.semiconductor.backend.service.UserService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/admin/registration-approvals")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class RegistrationApprovalController {

    private final RegistrationApprovalService registrationApprovalService;
    private final UserService userService;

    public RegistrationApprovalController(
            RegistrationApprovalService registrationApprovalService,
            UserService userService) {

        this.registrationApprovalService = registrationApprovalService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<RegistrationApprovalQueueItemResponseDto>>> getRegistrationApprovals(
            @RequestParam(defaultValue = "PENDING_REVIEW") RegistrationDraftStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "submittedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String keyword) {

        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Registration approvals fetched successfully",
                        registrationApprovalService.getRegistrationApprovals(pageable, status, keyword)));
    }

    @GetMapping("/{registrationDraftId}")
    public ResponseEntity<ApiResponse<RegistrationApprovalDetailResponseDto>> getRegistrationApprovalDetail(
            @PathVariable UUID registrationDraftId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Registration approval detail fetched successfully",
                        registrationApprovalService.getRegistrationApprovalDetail(registrationDraftId)));
    }

    @PostMapping("/{registrationDraftId}/approve")
    public ResponseEntity<ApiResponse<RegistrationApprovalActionResponseDto>> approveRegistration(
            Authentication authentication,
            @PathVariable UUID registrationDraftId,
            @RequestBody(required = false) ApproveRegistrationRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Registration approved successfully",
                        registrationApprovalService.approveRegistration(
                                registrationDraftId,
                                getReviewerUserId(authentication),
                                request != null ? request : new ApproveRegistrationRequestDto())));
    }

    @PostMapping("/{registrationDraftId}/reject")
    public ResponseEntity<ApiResponse<RegistrationApprovalActionResponseDto>> rejectRegistration(
            Authentication authentication,
            @PathVariable UUID registrationDraftId,
            @Valid @RequestBody RejectRegistrationRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Registration rejected successfully",
                        registrationApprovalService.rejectRegistration(
                                registrationDraftId,
                                getReviewerUserId(authentication),
                                request)));
    }

    private UUID getReviewerUserId(Authentication authentication) {
        UserResponseDto user = userService.getUserByEmail(authentication.getName());
        return user.getUserId();
    }
}
