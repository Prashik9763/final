package com.semiconductor.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateCompanyRequestDto {

    private String companyName;

    private String companyType;

    private String industry;

    @Email
    private String email;

    private String contactNumber;

    private String address;

    private String country;
}
