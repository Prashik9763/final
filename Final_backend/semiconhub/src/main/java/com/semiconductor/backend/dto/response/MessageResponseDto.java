package com.semiconductor.backend.dto.response;


import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessageResponseDto {

    private UUID messageId;

    private UUID senderId;

    private String senderName;

    private UUID receiverId;

    private String receiverName;

    private String relatedEntityType;

    private UUID relatedEntityId;

    private String messageText;

    private LocalDateTime sentAt;
}

