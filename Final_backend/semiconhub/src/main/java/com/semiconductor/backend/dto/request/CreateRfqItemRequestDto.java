package com.semiconductor.backend.dto.request;


import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRfqItemRequestDto {

    @NotNull
    private UUID rfqId;

    @NotNull
    private UUID chipId;

    @NotNull
    @Positive
    private Integer quantity;
    
    @NotNull
    @DecimalMin(value = "0.0")
    private BigDecimal expectedPrice;
}