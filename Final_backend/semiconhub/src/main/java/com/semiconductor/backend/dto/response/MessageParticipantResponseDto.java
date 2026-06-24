package com.semiconductor.backend.dto.response;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessageParticipantResponseDto {

    private UUID userId;
    private String userName;
    private String roleName;
    private UUID companyId;
    private String companyName;
    private String relatedEntityType;
    private UUID relatedEntityId;
    private String relatedEntityName;
    private boolean existingConversation;
}
