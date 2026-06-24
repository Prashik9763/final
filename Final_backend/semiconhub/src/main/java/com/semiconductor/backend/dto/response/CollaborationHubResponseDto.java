package com.semiconductor.backend.dto.response;


import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CollaborationHubResponseDto {

    private UUID collaborationId;

    private UUID projectId;

    private String projectName;

    private UUID manufacturerCompanyId;

    private String manufacturerCompanyName;

    private String ndaStatus;

    private String secureFilePath;

    private String communicationNotes;

    private String collaborationStatus;
}

