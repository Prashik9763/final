package com.semiconductor.backend.dto.request;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateShipmentRequestDto {

    @NotNull
    private UUID rfqId;

    @NotBlank
    private String trackingNumber;

    private String logisticsPartner;

    @NotBlank
    private String shipmentStatus;

    private LocalDateTime shippedAt;

    private LocalDateTime deliveredAt;
}