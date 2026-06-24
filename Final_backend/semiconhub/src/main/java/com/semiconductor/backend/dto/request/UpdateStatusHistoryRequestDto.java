package com.semiconductor.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateStatusHistoryRequestDto {

    @NotBlank
    private String oldStatus;

    @NotBlank
    private String newStatus;
}