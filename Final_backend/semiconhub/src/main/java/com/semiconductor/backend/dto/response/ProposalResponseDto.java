package com.semiconductor.backend.dto.response;


import java.math.BigDecimal;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProposalResponseDto {

    private UUID proposalId;

    private UUID feasibilityId;

    private UUID designerId;

    private String designerName;

    private String proposalTitle;

    private String proposalDescription;

    private BigDecimal estimatedBudget;

    private String proposalStatus;
}

