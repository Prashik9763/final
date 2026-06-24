package com.semiconductor.backend.dto.response;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessageConversationBootstrapResponseDto {

    private MessageParticipantResponseDto participant;
    private MessageCollaborationContextResponseDto collaborationContext;
    private boolean existingConversation;
    private List<MessageResponseDto> messages = new ArrayList<>();
}
