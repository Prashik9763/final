package com.semiconductor.backend.dto.response;


import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShipmentResponseDto {

    private UUID shipmentId;

    private UUID rfqId;

    private String trackingNumber;

    private String logisticsPartner;

    private String shipmentStatus;

    private LocalDateTime shippedAt;

    private LocalDateTime deliveredAt;
}

