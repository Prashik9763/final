package com.semiconductor.backend.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateDocumentRequestDto {

    @NotNull
    private UUID uploadedBy;

    @NotBlank
    private String entityType;

    @NotNull
    private UUID entityId;

    @NotBlank
    private String documentName;

    @NotBlank
    private String filePath;
}