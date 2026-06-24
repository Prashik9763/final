
package com.semiconductor.backend.dto.response;

import java.util.UUID;

import com.semiconductor.backend.enums.UserStatus;

import lombok.Data;

@Data
public class UserResponseDto {

    private UUID userId;

    private String fullName;

    private String email;

    private String phoneNumber;

    private UserStatus status;

    private UUID companyId;
    private String companyName;

    private UUID roleId;
    private String roleName;
    private String role;

    private UUID departmentId;
    private String departmentName;
}
