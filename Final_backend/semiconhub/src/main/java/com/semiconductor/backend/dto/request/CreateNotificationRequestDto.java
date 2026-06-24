package com.semiconductor.backend.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateNotificationRequestDto {

   
    private UUID userId;

  
    private String title;
 
    private String description;

    private String notificationType;
}