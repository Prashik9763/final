
package com.semiconductor.backend.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateDepartmentRequestDto {

    @NotBlank
    private String departmentName;

    private String description;

    @NotNull
    private UUID companyId;
}