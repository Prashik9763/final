package com.semiconductor.backend.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RealtimeEventResponseDto {

    private String eventType;
    private UUID userId;
    private String title;
    private String description;
    private String messageText;
    private UUID senderId;
    private String senderName;
    private UUID receiverId;
    private String relatedEntityType;
    private UUID relatedEntityId;
    private UUID notificationId;
    private UUID messageId;
    private UUID documentId;
    private String documentName;
    private String fileUrl;
    private LocalDateTime createdAt;
}
