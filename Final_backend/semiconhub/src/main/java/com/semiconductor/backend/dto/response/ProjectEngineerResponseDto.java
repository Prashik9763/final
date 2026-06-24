package com.semiconductor.backend.dto.response;


import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProjectEngineerResponseDto {

    private UUID projectEngineerId;

    private UUID projectId;

    private String projectName;

    private UUID engineerId;

    private String engineerName;

    private String assignedRole;

    private Integer allocationPercentage;
}

