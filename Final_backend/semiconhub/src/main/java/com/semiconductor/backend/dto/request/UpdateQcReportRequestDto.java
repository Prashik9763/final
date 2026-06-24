package com.semiconductor.backend.dto.request;

import com.semiconductor.backend.enums.QcStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateQcReportRequestDto {

    @NotNull
    private QcStatus qcStatus;

    private String defectNotes;
}