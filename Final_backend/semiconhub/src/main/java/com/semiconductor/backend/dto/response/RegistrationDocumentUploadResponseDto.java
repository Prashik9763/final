package com.semiconductor.backend.dto.response;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationDocumentUploadResponseDto {
    private UUID registrationDraftId;
    private DocumentResponseDto document;
}
