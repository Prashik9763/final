package com.semiconductor.backend.service;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

import com.semiconductor.backend.dto.request.CreateDepartmentRequestDto;
import com.semiconductor.backend.dto.request.UpdateDepartmentRequestDto;
import com.semiconductor.backend.dto.response.DepartmentResponseDto;

public interface DepartmentService {

    DepartmentResponseDto createDepartment(
            CreateDepartmentRequestDto request);

    DepartmentResponseDto getDepartmentById(
            UUID departmentId);

    List<DepartmentResponseDto> getAllDepartments();
    
    DepartmentResponseDto updateDepartment(
            UUID departmentId,
            UpdateDepartmentRequestDto request);

void deleteDepartment(UUID departmentId);



Page<DepartmentResponseDto> getDepartments(
        int page,
        int size,
        String sortBy,
        String direction);

Page<DepartmentResponseDto> getDepartmentsByCompany(
        UUID companyId,
        int page,
        int size);
}

