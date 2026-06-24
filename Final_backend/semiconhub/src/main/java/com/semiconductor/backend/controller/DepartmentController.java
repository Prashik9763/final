
package com.semiconductor.backend.controller;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateDepartmentRequestDto;
import com.semiconductor.backend.dto.request.UpdateDepartmentRequestDto;
import com.semiconductor.backend.dto.response.DepartmentResponseDto;
import com.semiconductor.backend.service.DepartmentService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/departments")
@SecurityRequirement(name = "bearerAuth")
@Validated
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(
            DepartmentService departmentService) {

        this.departmentService = departmentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DepartmentResponseDto>>
            createDepartment(
                    @Valid
                    @RequestBody
                    CreateDepartmentRequestDto request) {

        DepartmentResponseDto response =
                departmentService.createDepartment(
                        request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Department created successfully",
                        response));
    }

    @GetMapping("/{departmentId}")
    public ResponseEntity<ApiResponse<DepartmentResponseDto>>
            getDepartmentById(
                    @PathVariable UUID departmentId) {

        DepartmentResponseDto response =
                departmentService.getDepartmentById(
                        departmentId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Department fetched successfully",
                        response));
    }
    

@PutMapping("/{departmentId}")
public ResponseEntity<ApiResponse<DepartmentResponseDto>>
        updateDepartment(
                @PathVariable UUID departmentId,
                @Valid
                @RequestBody
                UpdateDepartmentRequestDto request) {

    DepartmentResponseDto response =
            departmentService.updateDepartment(
                    departmentId,
                    request);

    return ResponseEntity.ok(
            new ApiResponse<>(
                    true,
                    "Department updated successfully",
                    response));
}


@DeleteMapping("/{departmentId}")
public ResponseEntity<ApiResponse<String>>
        deleteDepartment(
                @PathVariable UUID departmentId) {

    departmentService.deleteDepartment(
            departmentId);

    return ResponseEntity.ok(
            new ApiResponse<>(
                    true,
                    "Department deleted successfully",
                    "SUCCESS"));
}
    @GetMapping
    public ResponseEntity<ApiResponse<List<DepartmentResponseDto>>>
            getAllDepartments() {

        List<DepartmentResponseDto> response =
                departmentService.getAllDepartments();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Departments fetched successfully",
                        response));
    }
    
    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<DepartmentResponseDto>>>
            getDepartmentsPaged(

                    @RequestParam(defaultValue = "0")
                    int page,

                    @RequestParam(defaultValue = "10")
                    int size,

                    @RequestParam(defaultValue = "departmentName")
                    String sortBy,

                    @RequestParam(defaultValue = "asc")
                    String direction) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Departments fetched successfully",
                        departmentService.getDepartments(
                                page,
                                size,
                                sortBy,
                                direction)));
    }
    @GetMapping("/company/{companyId}")
    public ResponseEntity<ApiResponse<Page<DepartmentResponseDto>>>
            getDepartmentsByCompany(

                    @PathVariable UUID companyId,

                    @RequestParam(defaultValue = "0")
                    int page,

                    @RequestParam(defaultValue = "10")
                    int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Departments fetched successfully",
                        departmentService.getDepartmentsByCompany(
                                companyId,
                                page,
                                size)));
    }
}