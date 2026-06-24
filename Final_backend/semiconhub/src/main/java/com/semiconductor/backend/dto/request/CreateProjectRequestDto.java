package com.semiconductor.backend.dto.request;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateProjectRequestDto {

    private UUID requirementId;

    private UUID proposalId;

    @NotBlank
    private String projectName;

    private String projectDescription;

    @FutureOrPresent
    private LocalDate startDate;

    @FutureOrPresent
    private LocalDate endDate;

    @NotBlank
    private String projectStatus;
}
