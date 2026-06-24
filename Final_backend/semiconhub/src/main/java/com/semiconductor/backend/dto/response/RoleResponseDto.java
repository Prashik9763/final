
package com.semiconductor.backend.dto.response;

import java.util.UUID;

import lombok.Data;

@Data
public class RoleResponseDto {

    private UUID roleId;

    private String roleName;

    private String roleDescription;
}
