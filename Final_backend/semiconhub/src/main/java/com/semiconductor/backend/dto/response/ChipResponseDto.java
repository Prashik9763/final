package com.semiconductor.backend.dto.response;


import java.math.BigDecimal;
import java.util.UUID;

import com.semiconductor.backend.enums.ChipType;
import com.semiconductor.backend.enums.Status;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChipResponseDto {

    private UUID chipId;

    private UUID manufacturerCompanyId;

    private String manufacturerCompanyName;

    private String chipName;

    private ChipType chipType;

    private String technologyNode;

    private String voltage;

    private String packageType;

    private Integer stockQuantity;

    private Integer moq;

    private String leadTime;

    private BigDecimal price;

    private Status status;
}
