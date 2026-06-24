package com.semiconductor.backend.dto.request;

import java.math.BigDecimal;

import com.semiconductor.backend.enums.ChipType;
import com.semiconductor.backend.enums.Status;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateChipRequestDto {

    @NotBlank
    private String chipName;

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
    
    @NotNull
    private Status status;
}