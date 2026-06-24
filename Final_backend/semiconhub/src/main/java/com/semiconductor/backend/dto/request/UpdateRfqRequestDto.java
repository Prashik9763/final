package com.semiconductor.backend.dto.request;

import java.util.UUID;

import com.semiconductor.backend.enums.RfqStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateRfqRequestDto {

    private UUID requirementId;

    @NotBlank
    private String rfqType;

    @NotBlank
    private String priority;

    private RfqStatus status;
}