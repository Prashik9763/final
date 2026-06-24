package com.semiconductor.backend.dto.request;

import java.math.BigDecimal;
import java.util.UUID;

import com.semiconductor.backend.enums.ChipType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateChipRequestDto {

    @NotNull
    private UUID manufacturerCompanyId;

    @NotBlank
    private String chipName;

    @NotNull
    private ChipType chipType;

    private String technologyNode;

    private String voltage;

    private String packageType;

    @NotNull
    private Integer stockQuantity;

    @NotNull
    private Integer moq;

    private String leadTime;

    @NotNull
    private BigDecimal price;
}