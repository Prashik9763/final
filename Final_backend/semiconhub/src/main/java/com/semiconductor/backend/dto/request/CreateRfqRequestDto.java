package com.semiconductor.backend.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRfqRequestDto {

    @NotNull
    private UUID requirementId;

    @NotNull
    private UUID buyerCompanyId;

    @NotNull
    private UUID supplierCompanyId;

    @NotBlank
    private String rfqType;

    @NotBlank
    private String priority;
}
