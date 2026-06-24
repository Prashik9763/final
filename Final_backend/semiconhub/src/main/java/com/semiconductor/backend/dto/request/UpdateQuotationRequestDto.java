package com.semiconductor.backend.dto.request;

import java.math.BigDecimal;

import com.semiconductor.backend.enums.Status;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateQuotationRequestDto {

    @NotNull
    private BigDecimal quotedPrice;

    private String estimatedDelivery;

    private String remarks;

    private Status status;
}