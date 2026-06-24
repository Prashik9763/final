
package com.semiconductor.backend.dto.request;

import java.util.UUID;

import com.semiconductor.backend.enums.UserStatus;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateUserRequestDto {

    @NotNull
    private UUID companyId;

    @NotNull
    private UUID roleId;

    private UUID departmentId;

    @NotBlank
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank
    private String password;

    @Pattern(
            regexp = "^[0-9+()\\-\\s]{7,20}$",
            message = "Invalid phone number format")
    private String phoneNumber;

    private UserStatus status;
}

