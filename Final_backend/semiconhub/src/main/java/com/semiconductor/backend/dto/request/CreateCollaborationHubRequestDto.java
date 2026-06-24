package com.semiconductor.backend.dto.request;


import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCollaborationHubRequestDto {

	@NotNull
    private UUID projectId;

	@NotNull
    private UUID manufacturerCompanyId;

	@NotNull
    private String ndaStatus;

    private String secureFilePath;

    private String communicationNotes;

    @NotNull
    private String collaborationStatus;
}

