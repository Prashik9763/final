package com.semiconductor.backend.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateMessageRequestDto {

    @NotNull
    private UUID senderId;

    @NotNull
    private UUID receiverId;

    @NotBlank
    private String relatedEntityType;

    @NotNull
    private UUID relatedEntityId;

    @NotBlank(message = "Message text cannot be empty")
    private String messageText;
}