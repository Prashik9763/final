package com.semiconductor.backend.dto.response;


import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProjectMilestoneResponseDto {

    private UUID milestoneId;

    private UUID projectId;

    private String projectName;

    private String milestoneName;

    private String milestoneDescription;

    private LocalDate targetDate;

    private String milestoneStatus;
}

