
package com.semiconductor.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateRoleRequestDto {

    @NotBlank
    private String roleName;

    private String roleDescription;
}

