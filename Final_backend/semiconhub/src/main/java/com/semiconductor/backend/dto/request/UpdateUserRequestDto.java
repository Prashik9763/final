package com.semiconductor.backend.dto.request;

import java.util.UUID;

import com.semiconductor.backend.enums.UserStatus;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateUserRequestDto {

    private String fullName;

    @Email(message = "Invalid email format")
    private String email;

    @Pattern(
            regexp = "^[0-9+()\\-\\s]{7,20}$",
            message = "Invalid phone number format")
    private String phoneNumber;

    private UserStatus status;

    private UUID companyId;

    private UUID roleId;

    private UUID departmentId;
}
