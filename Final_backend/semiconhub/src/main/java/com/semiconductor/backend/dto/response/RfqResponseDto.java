package com.semiconductor.backend.dto.response;


import java.math.BigDecimal;
import java.util.UUID;

import com.semiconductor.backend.enums.RfqStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RfqResponseDto {

    private UUID rfqId;

    private UUID requirementId;

    private String requirementTitle;

    private UUID buyerCompanyId;

    private String buyerCompanyName;

    private UUID supplierCompanyId;

    private String supplierCompanyName;

    private String rfqType;

    private String priority;

    private String chipName;

    private Integer quantity;

    private String leadTime;

    private String technicalRequirements;

    private BigDecimal budget;

    private RfqStatus status;
}


