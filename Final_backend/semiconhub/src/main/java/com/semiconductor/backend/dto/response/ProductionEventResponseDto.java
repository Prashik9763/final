package com.semiconductor.backend.dto.response;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductionEventResponseDto {

    private UUID eventId;

    private UUID batchId;

    private String batchCode;

    private String eventDescription;
}

