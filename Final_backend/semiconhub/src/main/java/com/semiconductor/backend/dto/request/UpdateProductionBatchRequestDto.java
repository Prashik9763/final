package com.semiconductor.backend.dto.request;

import com.semiconductor.backend.enums.Status;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProductionBatchRequestDto {

    @NotNull
    @Min(1)
    private Integer quantity;

    @NotNull
    @Min(0)
    @Max(100)
    private Integer progressPercentage;

    @NotNull
    private Status status;
}