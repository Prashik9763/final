package com.semiconductor.backend.dto.response;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProjectResponseDto {

    private UUID projectId;

    private UUID proposalId;

    private String proposalTitle;

    private String projectName;

    private String projectDescription;

    private UUID coordinatorId;

    private String coordinatorName;

    private LocalDate startDate;

    private LocalDate endDate;

    private String projectStatus;
}

