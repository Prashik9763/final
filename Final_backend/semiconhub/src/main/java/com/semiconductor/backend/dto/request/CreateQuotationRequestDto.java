package com.semiconductor.backend.dto.request;


import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateQuotationRequestDto {

    @NotNull
    private UUID rfqId;

    @NotNull
    private UUID quotedBy;

    @NotNull
    private BigDecimal quotedPrice;

    private String estimatedDelivery;

    private String remarks;
}


