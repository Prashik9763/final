package com.semiconductor.backend.dto.response;


import java.util.UUID;

import com.semiconductor.backend.enums.Status;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductionBatchResponseDto {

    private UUID batchId;

    private String batchCode;

    private UUID chipId;

    private String chipName;

    private UUID manufacturerCompanyId;

    private String manufacturerCompanyName;

    private UUID createdBy;

    private String createdByName;

    private Integer quantity;

    private Integer progressPercentage;

    private Status status;
}

