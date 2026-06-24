package com.semiconductor.backend.dto.response;


import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationResponseDto {

    private UUID notificationId;

    private UUID userId;

    private String userName;

    private String title;

    private String description;

    private String notificationType;

    private Boolean isRead;

    private LocalDateTime createdAt;
}
