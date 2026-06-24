package com.semiconductor.backend.dto.response;


import java.math.BigDecimal;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryResponseDto {

    private UUID inventoryId;

    private UUID distributorCompanyId;

    private String distributorCompanyName;

    private UUID chipId;

    private String chipName;

    private String warehouseLocation;

    private Integer quantity;

    private BigDecimal unitPrice;

    private String inventoryStatus;

    private String imageUrl;
}
