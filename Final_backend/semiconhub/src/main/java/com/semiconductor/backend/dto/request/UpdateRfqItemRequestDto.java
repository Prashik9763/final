package com.semiconductor.backend.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateRfqItemRequestDto {

    @NotNull
    private Integer quantity;

    @NotNull
    private BigDecimal expectedPrice;
}