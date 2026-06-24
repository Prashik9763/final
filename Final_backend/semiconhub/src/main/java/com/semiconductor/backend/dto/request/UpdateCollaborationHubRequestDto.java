package com.semiconductor.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCollaborationHubRequestDto {

 
    private String ndaStatus;

    private String secureFilePath;

    private String communicationNotes;
 
    private String collaborationStatus;
}