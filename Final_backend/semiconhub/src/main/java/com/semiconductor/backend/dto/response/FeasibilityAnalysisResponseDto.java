package com.semiconductor.backend.dto.response;


import java.math.BigDecimal;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FeasibilityAnalysisResponseDto {

    private UUID feasibilityId;

    private UUID requirementId;

    private String requirementTitle;

    private UUID buyerCompanyId;

    private String buyerCompanyName;

    private UUID analystId;

    private String analystName;

    private String feasibilityStatus;

    private BigDecimal estimatedCost;

    private Integer estimatedDurationDays;

    private String remarks;
}

