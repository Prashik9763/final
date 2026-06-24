package com.semiconductor.backend.dto.request;


import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateProductionBatchRequestDto {

    @NotNull
    private UUID chipId;

    @NotNull
    private UUID manufacturerCompanyId;

    @NotNull
    private UUID createdBy;

    @NotBlank
    private String batchCode;

    @Min(1)
    private Integer quantity;
}

