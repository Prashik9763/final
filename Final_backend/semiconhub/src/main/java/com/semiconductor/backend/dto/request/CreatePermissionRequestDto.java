package com.semiconductor.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreatePermissionRequestDto {

    @NotBlank
    private String permissionName;

    @NotBlank
    private String moduleName;
}