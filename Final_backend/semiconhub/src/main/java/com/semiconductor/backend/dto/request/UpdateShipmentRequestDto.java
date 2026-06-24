package com.semiconductor.backend.dto.request;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateShipmentRequestDto {

    private String logisticsPartner;

    
    private String shipmentStatus;

    private LocalDateTime shippedAt;

    private LocalDateTime deliveredAt;
}