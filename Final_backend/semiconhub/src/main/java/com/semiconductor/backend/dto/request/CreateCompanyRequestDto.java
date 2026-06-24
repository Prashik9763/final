package com.semiconductor.backend.dto.request;

import com.semiconductor.backend.enums.CompanyType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateCompanyRequestDto {

    @NotBlank
    private String companyName;

    @NotNull
    private CompanyType companyType;

    private String industry;

    private String gstNumber;

    @Email
    private String email;

    private String contactNumber;

    private String address;

    private String country;
}