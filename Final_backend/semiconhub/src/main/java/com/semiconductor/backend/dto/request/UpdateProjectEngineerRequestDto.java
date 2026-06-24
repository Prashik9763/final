package com.semiconductor.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProjectEngineerRequestDto {

    @NotBlank
    private String assignedRole;

    private Integer allocationPercentage;
}