package com.semiconductor.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RejectRegistrationRequestDto {

    @NotBlank(message = "Review notes are required for rejection")
    private String reviewNotes;
}
