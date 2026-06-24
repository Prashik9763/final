package com.semiconductor.backend.dto.request;


import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateFeasibilityAnalysisRequestDto {

    @NotNull
    private UUID requirementId;

    @NotNull
    private UUID analystId;

    private String remarks;
    
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal estimatedCost;

    @Min(0)
    private Integer estimatedDurationDays;

    @NotBlank(message = "Feasibility status is required")
    private String feasibilityStatus;




}

