package com.semiconductor.backend.dto.response;


import java.math.BigDecimal;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RfqItemResponseDto {

    private UUID rfqItemId;

    private UUID rfqId;

    private UUID chipId;

    private String chipName;

    private Integer quantity;

    private BigDecimal expectedPrice;
}
