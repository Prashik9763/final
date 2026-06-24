package com.semiconductor.backend.dto.request;


import java.time.LocalDate;

import com.semiconductor.backend.enums.ContractStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateContractRequestDto {

    private ContractStatus contractStatus;

    private LocalDate startDate;

    private LocalDate endDate;
}


