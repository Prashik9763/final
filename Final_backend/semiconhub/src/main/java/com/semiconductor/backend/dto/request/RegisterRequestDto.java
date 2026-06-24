package com.semiconductor.backend.dto.request;

import com.semiconductor.backend.enums.CompanyType;
import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequestDto {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;

    @NotBlank(message = "Mobile number is required")
    @Pattern(
            regexp = "^\\+\\d{1,3}\\s\\d{7,15}$",
            message = "Mobile number must include a country code and 7 to 15 digits")
    private String phoneNumber;

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Company website is required")
    private String companyWebsite;

    @NotBlank(message = "Company country is required")
    private String companyCountry;

    @NotBlank(message = "GST / registration number is required")
    private String gstNumber;

    @NotBlank(message = "Admin role is required")
    private String adminRole;

    @NotNull(message = "Company type is required")
    private CompanyType companyType;

    @NotNull(message = "Registration draft is required")
    private UUID registrationDraftId;

    @AssertTrue(message = "Terms acceptance is required")
    private boolean termsAccepted;
}
