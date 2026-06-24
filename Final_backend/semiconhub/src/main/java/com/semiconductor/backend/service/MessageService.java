package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.dto.request.CreateMessageRequestDto;
import com.semiconductor.backend.dto.request.UpdateMessageRequestDto;
import com.semiconductor.backend.dto.response.MessageCollaborationContextResponseDto;
import com.semiconductor.backend.dto.response.MessageConversationBootstrapResponseDto;
import com.semiconductor.backend.dto.response.MessageParticipantResponseDto;
import com.semiconductor.backend.dto.response.MessageResponseDto;

public interface MessageService {

    MessageResponseDto createMessage(
            CreateMessageRequestDto request);

    MessageResponseDto getMessageById(
            UUID messageId);

    List<MessageResponseDto> getAllMessages();

    MessageResponseDto updateMessage(
            UUID messageId,
            UpdateMessageRequestDto request);

    void deleteMessage(
            UUID messageId);
    
    List<MessageResponseDto> getMessagesByEntity(
            String relatedEntityType,
            UUID relatedEntityId);
    
    List<MessageResponseDto> getConversation(
            UUID senderId,
            UUID receiverId);

    Page<MessageResponseDto> getPagedMessages(Pageable pageable);

    Page<MessageResponseDto> getPagedMessages(
            String actorEmail,
            Pageable pageable);

    List<MessageParticipantResponseDto> getParticipantDirectory(
            String actorEmail);

    List<MessageCollaborationContextResponseDto> getCollaborationContexts(
            String actorEmail);

    MessageConversationBootstrapResponseDto getConversationBootstrap(
            String actorEmail,
            UUID participantId);
}
