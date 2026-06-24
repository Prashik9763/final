package com.semiconductor.backend.dto.response;


import java.util.UUID;

import com.semiconductor.backend.enums.QcStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QcReportResponseDto {

    private UUID qcReportId;

    private UUID batchId;

    private String batchCode;

    private UUID inspectorId;

    private String inspectorName;

    private QcStatus qcStatus;

    private String defectNotes;
}
