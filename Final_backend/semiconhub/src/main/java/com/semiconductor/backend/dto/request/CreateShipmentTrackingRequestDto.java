package com.semiconductor.backend.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateShipmentTrackingRequestDto {

    @NotNull
    private UUID shipmentId;

    @NotBlank
    private String location;

    @NotBlank
    private String trackingStatus;
}