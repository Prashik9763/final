package com.semiconductor.backend.dto.request;


import java.time.LocalDate;
import java.util.UUID;

import com.semiconductor.backend.enums.ContractStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateContractRequestDto {

    private UUID rfqId;

    @NotNull
    private UUID buyerCompanyId;

    @NotNull
    private UUID supplierCompanyId;

    private ContractStatus contractStatus;

    private LocalDate startDate;

    private LocalDate endDate;
}

