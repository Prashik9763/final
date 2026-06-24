
package com.semiconductor.backend.dto.response;

import java.util.UUID;

import lombok.Data;

@Data
public class PermissionResponseDto {

    private UUID permissionId;

    private String permissionName;

    private String moduleName;
}
