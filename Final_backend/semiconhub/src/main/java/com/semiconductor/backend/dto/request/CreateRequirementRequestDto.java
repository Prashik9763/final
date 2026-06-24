package com.semiconductor.backend.dto.request;


import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRequirementRequestDto {

    @NotNull
    private UUID buyerCompanyId;

    @NotNull
    private UUID createdBy;

    @NotBlank
    private String title;

    @Valid
    private String requirementType;

    @Valid
    private String chipCategory;

    @Valid
    private Integer quantity;

    @Valid
    private BigDecimal budget;

    @Valid
    private String expectedTimeline;

    @Valid
    private String technicalSpecifications;
}


