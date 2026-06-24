package com.semiconductor.backend.dto.response;


import java.math.BigDecimal;
import java.util.UUID;

import com.semiconductor.backend.enums.RequirementStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequirementResponseDto {

    private UUID requirementId;

    private UUID buyerCompanyId;

    private String buyerCompanyName;

    private UUID createdBy;

    private String createdByName;

    private String title;

    private String requirementType;

    private String chipCategory;

    private Integer quantity;

    private BigDecimal budget;

    private String expectedTimeline;

    private String technicalSpecifications;

    private RequirementStatus status;
}

