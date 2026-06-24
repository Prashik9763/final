package com.semiconductor.backend.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderTrackingUpdateResponseDto {

    private UUID trackingUpdateId;

    private UUID orderId;

    private String trackingStatus;

    private String location;

    private String trackingNumber;

    private String logisticsPartner;

    private String notes;

    private UUID updatedBy;

    private String updatedByName;

    private LocalDateTime updatedAt;
}
