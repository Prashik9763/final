package com.semiconductor.backend.dto.response;

import java.util.UUID;

import com.semiconductor.backend.enums.CompanyStatus;
import com.semiconductor.backend.enums.CompanyType;

import lombok.Data;

@Data
public class CompanyResponseDto {

    private UUID companyId;

    private String companyName;

    private CompanyType companyType;

    private String industry;

    private String gstNumber;

    private String email;

    private String contactNumber;

    private String address;

    private String country;

    private CompanyStatus status;
}

