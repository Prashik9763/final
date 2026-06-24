package com.semiconductor.backend.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateAnalyticsReportRequestDto {

    @NotNull
    private UUID companyId;

    @NotBlank
    private String reportType;

    @NotBlank
    private String metricValue;
}