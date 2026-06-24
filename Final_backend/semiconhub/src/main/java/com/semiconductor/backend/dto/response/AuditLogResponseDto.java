package com.semiconductor.backend.dto.response;


import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuditLogResponseDto {

    private UUID auditId;

    private UUID userId;

    private String userName;

    private String actionType;

    private String entityType;

    private UUID entityId;

    private String actionDetails;

    private LocalDateTime createdAt;
}

