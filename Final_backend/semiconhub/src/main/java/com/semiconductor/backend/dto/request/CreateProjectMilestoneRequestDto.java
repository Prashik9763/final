package com.semiconductor.backend.dto.request;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateProjectMilestoneRequestDto {

    @NotNull
    private UUID projectId;

    @NotBlank
    private String milestoneName;

    private String milestoneDescription;

    private LocalDate targetDate;

    @NotBlank
    private String milestoneStatus;
}