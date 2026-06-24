package com.semiconductor.backend.serviceimpl;


import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateAuditLogRequestDto;
import com.semiconductor.backend.dto.request.UpdateAuditLogRequestDto;
import com.semiconductor.backend.dto.response.AuditLogResponseDto;
import com.semiconductor.backend.entity.AuditLog;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.AuditLogRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.AuditLogService;

import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuditLogServiceImpl
        implements AuditLogService {

    private final AuditLogRepository repository;
    private final UserRepository userRepository;

    public AuditLogServiceImpl(
            AuditLogRepository repository,
            UserRepository userRepository) {

        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Override
    public AuditLogResponseDto createAuditLog(
            CreateAuditLogRequestDto request) {

        User user =
                userRepository.findById(
                        request.getUserId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"));

        AuditLog auditLog =
                new AuditLog();

        auditLog.setUser(user);
        auditLog.setActionType(request.getActionType());
        auditLog.setEntityType(request.getEntityType());
        auditLog.setEntityId(request.getEntityId());
        auditLog.setActionDetails(request.getActionDetails());

        return mapToResponse(
                repository.save(auditLog));
    }

    @Override
    public AuditLogResponseDto getAuditLogById(
            UUID auditId) {

        return mapToResponse(
                repository.findById(auditId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Audit log not found")));
    }

    @Override
    public List<AuditLogResponseDto> getAllAuditLogs() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AuditLogResponseDto updateAuditLog(
            UUID auditId,
            UpdateAuditLogRequestDto request) {

        AuditLog auditLog =
                repository.findById(auditId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Audit log not found"));

        if (request.getActionType() != null) {
            auditLog.setActionType(
                    request.getActionType());
        }

        if (request.getActionDetails() != null) {
            auditLog.setActionDetails(
                    request.getActionDetails());
        }

        return mapToResponse(
                repository.save(auditLog));
    }

    @Override
    public void deleteAuditLog(UUID auditId) {

        AuditLog auditLog =
                repository.findById(auditId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Audit log not found"));

        repository.delete(auditLog);
    }

    private AuditLogResponseDto mapToResponse(
            AuditLog auditLog) {

        AuditLogResponseDto dto =
                new AuditLogResponseDto();

        dto.setAuditId(auditLog.getAuditId());
        dto.setUserId(auditLog.getUser().getUserId());
        dto.setUserName(auditLog.getUser().getFullName());
        dto.setActionType(auditLog.getActionType());
        dto.setEntityType(auditLog.getEntityType());
        dto.setEntityId(auditLog.getEntityId());
        dto.setActionDetails(auditLog.getActionDetails());
        dto.setCreatedAt(auditLog.getCreatedAt());

        return dto;
    }
}


