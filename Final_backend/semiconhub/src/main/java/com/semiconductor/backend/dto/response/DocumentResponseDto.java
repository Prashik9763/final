package com.semiconductor.backend.dto.response;


import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentResponseDto {

    private UUID documentId;

    private UUID uploadedBy;

    private String uploadedByName;

    private String entityType;

    private UUID entityId;

    private String documentName;

    private String filePath;

    private LocalDateTime uploadedAt;
}



