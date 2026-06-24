package com.semiconductor.backend.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateFeasibilityAnalysisRequestDto {

    @NotBlank
    private String feasibilityStatus;

    private BigDecimal estimatedCost;

    private Integer estimatedDurationDays;

    private String remarks;
}
