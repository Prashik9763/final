package com.semiconductor.backend.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateRolePermissionRequestDto {

    @NotNull
    private UUID roleId;

    @NotNull
    private UUID permissionId;
}
