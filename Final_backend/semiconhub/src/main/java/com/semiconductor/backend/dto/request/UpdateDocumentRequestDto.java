package com.semiconductor.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDocumentRequestDto {

    @NotBlank
    private String documentName;

    @NotBlank
    private String filePath;
}