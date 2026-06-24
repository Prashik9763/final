package com.semiconductor.backend.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProjectMilestoneRequestDto {

    @NotBlank
    private String milestoneName;

    private String milestoneDescription;

    private LocalDate targetDate;

    @NotBlank
    private String milestoneStatus;
}