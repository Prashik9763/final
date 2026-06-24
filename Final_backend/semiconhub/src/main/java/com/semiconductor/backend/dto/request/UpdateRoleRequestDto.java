package com.semiconductor.backend.dto.request;

import com.semiconductor.backend.enums.Status;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateRoleRequestDto {

    @NotBlank
    private String roleName;

    private String roleDescription;

    private Status status;
}