package com.semiconductor.backend.dto.response;


import java.math.BigDecimal;
import java.util.UUID;

import com.semiconductor.backend.enums.QuotationStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QuotationResponseDto {

    private UUID quotationId;

    private UUID rfqId;

    private UUID quotedBy;

    private String quotedByName;

    private BigDecimal quotedPrice;

    private String estimatedDelivery;

    private String remarks;

    private QuotationStatus status;


}

