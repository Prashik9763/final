package com.semiconductor.backend.dto.response;


import java.time.LocalDate;
import java.util.UUID;

import com.semiconductor.backend.enums.ContractStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContractResponseDto {

    private UUID contractId;

    private UUID rfqId;

    private UUID buyerCompanyId;

    private String buyerCompanyName;

    private UUID supplierCompanyId;

    private String supplierCompanyName;

    private ContractStatus contractStatus;

    private String contractDocument;

    private LocalDate startDate;

    private LocalDate endDate;
}

