package com.semiconductor.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthPlatformMetricsResponseDto {

    private long rfqsProcessed;

    private long manufacturers;

    private long designPartners;
}
