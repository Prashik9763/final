package com.semiconductor.backend.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProjectRequestDto {

    @NotBlank
    private String projectName;

    private String projectDescription;

    private LocalDate startDate;

    private LocalDate endDate;

    @NotBlank
    private String projectStatus;
}