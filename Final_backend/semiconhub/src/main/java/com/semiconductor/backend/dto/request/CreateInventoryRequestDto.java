package com.semiconductor.backend.dto.request;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateInventoryRequestDto {

    @NotNull
    private UUID distributorCompanyId;

    @NotNull
    private UUID chipId;

    private String warehouseLocation;

    @NotNull
    @Min(0)
    private Integer quantity;

    @NotNull
    private BigDecimal unitPrice;

    @NotBlank
    private String inventoryStatus;

    private String imageUrl;
}
