package com.semiconductor.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAnalyticsReportRequestDto {


    private String reportType;

 
    private String metricValue;
}