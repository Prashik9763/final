package com.semiconductor.backend.dto.response;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessageCollaborationContextResponseDto {

    private String relatedEntityType;
    private UUID relatedEntityId;
    private String relatedEntityName;
    private String scopeLabel;
}
