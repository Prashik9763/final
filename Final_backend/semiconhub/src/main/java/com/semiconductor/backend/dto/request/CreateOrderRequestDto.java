package com.semiconductor.backend.dto.request;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateOrderRequestDto {

    private UUID inventoryId;

    private Integer quantity;

    private String shippingAddress;
}
