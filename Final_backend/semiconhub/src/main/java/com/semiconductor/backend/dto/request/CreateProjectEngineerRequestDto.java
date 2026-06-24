package com.semiconductor.backend.dto.request;


import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateProjectEngineerRequestDto {

    @NotNull
    private UUID projectId;

    @NotNull
    private UUID engineerId;

    private String assignedRole;

    private Integer allocationPercentage;
}
		
