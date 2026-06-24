package com.semiconductor.backend.dto.response;


import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShipmentTrackingResponseDto {

    private UUID trackingId;

    private UUID shipmentId;

    private String trackingNumber;

    private String location;

    private String trackingStatus;
}


