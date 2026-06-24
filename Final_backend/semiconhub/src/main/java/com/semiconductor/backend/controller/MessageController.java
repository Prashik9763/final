package com.semiconductor.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateMessageRequestDto;
import com.semiconductor.backend.dto.request.UpdateMessageRequestDto;
import com.semiconductor.backend.dto.response.MessageCollaborationContextResponseDto;
import com.semiconductor.backend.dto.response.MessageConversationBootstrapResponseDto;
import com.semiconductor.backend.dto.response.MessageParticipantResponseDto;
import com.semiconductor.backend.dto.response.MessageResponseDto;
import com.semiconductor.backend.service.MessageService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/messages")
@SecurityRequirement(name = "bearerAuth")
public class MessageController {

    private final MessageService service;

    public MessageController(
            MessageService service) {

        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MessageResponseDto>>
            createMessage(
                    Authentication authentication,
            		@Valid
                    @RequestBody
                    CreateMessageRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Message created successfully",
                        service.createMessage(request)));
    }

    @GetMapping("/{messageId}")
    public ResponseEntity<ApiResponse<MessageResponseDto>>
            getMessageById(
                    @PathVariable UUID messageId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Message fetched successfully",
                        service.getMessageById(messageId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MessageResponseDto>>>
            getAllMessages() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Messages fetched successfully",
                        service.getAllMessages()));
    }

    @PutMapping("/{messageId}")
    public ResponseEntity<ApiResponse<MessageResponseDto>>
            updateMessage(
                    @PathVariable UUID messageId,
                    @Valid
                    @RequestBody UpdateMessageRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Message updated successfully",
                        service.updateMessage(
                                messageId,
                                request)));
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<ApiResponse<String>>
            deleteMessage(
                    @PathVariable UUID messageId) {

        service.deleteMessage(messageId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Message deleted successfully",
                        "SUCCESS"));
    }
    
    @GetMapping("/entity/{relatedEntityType}/{relatedEntityId}")
    public ResponseEntity<ApiResponse<List<MessageResponseDto>>>
            getMessagesByEntity(

                    @PathVariable String relatedEntityType,

                    @PathVariable UUID relatedEntityId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Messages fetched successfully",
                        service.getMessagesByEntity(
                                relatedEntityType,
                                relatedEntityId)));
    }
    
    @GetMapping("/conversation")
    public ResponseEntity<ApiResponse<List<MessageResponseDto>>>
            getConversation(

                    @RequestParam UUID senderId,

                    @RequestParam UUID receiverId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Conversation fetched successfully",
                        service.getConversation(
                                senderId,
                                receiverId)));
    }

    @GetMapping("/participants")
    public ResponseEntity<ApiResponse<List<MessageParticipantResponseDto>>>
            getParticipantDirectory(
                    Authentication authentication) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Participants fetched successfully",
                        service.getParticipantDirectory(
                                authentication.getName())));
    }

    @GetMapping("/collaboration-contexts")
    public ResponseEntity<ApiResponse<List<MessageCollaborationContextResponseDto>>>
            getCollaborationContexts(
                    Authentication authentication) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Collaboration contexts fetched successfully",
                        service.getCollaborationContexts(
                                authentication.getName())));
    }

    @GetMapping("/bootstrap")
    public ResponseEntity<ApiResponse<MessageConversationBootstrapResponseDto>>
            getConversationBootstrap(
                    Authentication authentication,
                    @RequestParam UUID participantId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Conversation bootstrap fetched successfully",
                        service.getConversationBootstrap(
                                authentication.getName(),
                                participantId)));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<MessageResponseDto>>>
            getPagedMessages(
                    Authentication authentication,
                    Pageable pageable) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Paged messages fetched successfully",
                        service.getPagedMessages(
                                authentication.getName(),
                                pageable)));
    }
    
}
