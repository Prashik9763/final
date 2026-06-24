package com.semiconductor.backend.dto.request;


import java.util.UUID;

import com.semiconductor.backend.enums.QcStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter	
public class CreateQcReportRequestDto {

    @NotNull
    private UUID batchId;

    @NotNull
    private UUID inspectorId;

    @NotNull
    private QcStatus qcStatus;

    private String defectNotes;
}


