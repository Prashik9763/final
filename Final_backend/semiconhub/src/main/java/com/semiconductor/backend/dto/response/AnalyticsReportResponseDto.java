package com.semiconductor.backend.dto.response;


import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnalyticsReportResponseDto {

    private UUID analyticsId;

    private UUID companyId;

    private String companyName;

    private String reportType;

    private String metricValue;

    private LocalDateTime generatedAt;
}

