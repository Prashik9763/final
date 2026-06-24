package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import com.semiconductor.backend.dto.request.CreateAuditLogRequestDto;
import com.semiconductor.backend.dto.request.UpdateAuditLogRequestDto;
import com.semiconductor.backend.dto.response.AuditLogResponseDto;

public interface AuditLogService {

    AuditLogResponseDto createAuditLog(
            CreateAuditLogRequestDto request);

    AuditLogResponseDto getAuditLogById(
            UUID auditId);

    List<AuditLogResponseDto> getAllAuditLogs();

    AuditLogResponseDto updateAuditLog(
            UUID auditId,
            UpdateAuditLogRequestDto request);

    void deleteAuditLog(
            UUID auditId);
}
