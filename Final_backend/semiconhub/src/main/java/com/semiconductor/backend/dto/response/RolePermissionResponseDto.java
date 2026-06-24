
package com.semiconductor.backend.dto.response;

import java.util.UUID;

import lombok.Data;

@Data
public class RolePermissionResponseDto {

    private UUID rolePermissionId;

    private UUID roleId;

    private String roleName;

    private UUID permissionId;

    private String permissionName;
}
