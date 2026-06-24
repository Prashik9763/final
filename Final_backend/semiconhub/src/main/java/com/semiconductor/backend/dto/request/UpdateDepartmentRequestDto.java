package com.semiconductor.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateDepartmentRequestDto {

   
    private String departmentName;

    private String description;
}