
package com.semiconductor.backend.dto.response;

import java.util.UUID;

import lombok.Data;

@Data
public class DepartmentResponseDto {

    private UUID departmentId;

    private String departmentName;

    private String description;

    private UUID companyId;

    private String companyName;
}