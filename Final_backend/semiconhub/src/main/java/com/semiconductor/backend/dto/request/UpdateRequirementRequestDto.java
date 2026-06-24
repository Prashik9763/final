package com.semiconductor.backend.dto.request;


import java.math.BigDecimal;

import com.semiconductor.backend.enums.RequirementStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateRequirementRequestDto {

    private String title;

    private String requirementType;

    private String chipCategory;

    private Integer quantity;

    private BigDecimal budget;

    private String expectedTimeline;

    private String technicalSpecifications;

    private RequirementStatus status;
}

