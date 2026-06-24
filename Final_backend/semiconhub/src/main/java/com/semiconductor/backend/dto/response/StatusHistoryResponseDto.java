package com.semiconductor.backend.dto.response;


import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatusHistoryResponseDto {

    private UUID historyId;

    private String entityType;

    private UUID entityId;

    private String oldStatus;

    private String newStatus;

    private UUID updatedBy;

    private String updatedByName;

    private LocalDateTime updatedAt;
}
