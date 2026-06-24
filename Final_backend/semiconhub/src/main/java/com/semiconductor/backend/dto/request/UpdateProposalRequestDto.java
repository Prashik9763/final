package com.semiconductor.backend.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProposalRequestDto {

    
    private String proposalTitle;

    private String proposalDescription;

    private BigDecimal estimatedBudget;

    
    private String proposalStatus;
}