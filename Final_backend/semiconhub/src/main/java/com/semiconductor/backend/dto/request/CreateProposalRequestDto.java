package com.semiconductor.backend.dto.request;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateProposalRequestDto {

    @NotNull
    private UUID feasibilityId;

    @NotNull
    private UUID designerId;

    @NotBlank
    private String proposalTitle;

    private String proposalDescription;

    private BigDecimal estimatedBudget;

    @NotBlank
    private String proposalStatus;
}