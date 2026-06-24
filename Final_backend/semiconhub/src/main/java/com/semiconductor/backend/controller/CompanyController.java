package com.semiconductor.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateCompanyRequestDto;
import com.semiconductor.backend.dto.request.UpdateCompanyRequestDto;
import com.semiconductor.backend.dto.response.CompanyResponseDto;
import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.service.CompanyService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import com.semiconductor.backend.enums.CompanyStatus;
import org.springframework.data.domain.Page;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/companies")
@SecurityRequirement(name = "bearerAuth")
@Validated
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(
            CompanyService companyService) {

        this.companyService = companyService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CompanyResponseDto>>
            createCompany(
                    @Valid
                    @RequestBody
                    CreateCompanyRequestDto request) {

        CompanyResponseDto response =
                companyService.createCompany(
                        request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Company created successfully",
                        response));
    }
    

@GetMapping("/paged")
public ResponseEntity<ApiResponse<Page<CompanyResponseDto>>>
        getCompaniesPaged(

                @RequestParam(defaultValue = "0")
                int page,

                @RequestParam(defaultValue = "10")
                int size,

                @RequestParam(defaultValue = "companyName")
                String sortBy,

                @RequestParam(defaultValue = "asc")
                String direction) {

    return ResponseEntity.ok(
            new ApiResponse<>(
                    true,
                    "Companies fetched successfully",
                    companyService.getCompanies(
                            page,
                            size,
                            sortBy,
                            direction)));
}



		@GetMapping("/search")
		public ResponseEntity<ApiResponse<Page<CompanyResponseDto>>>
		        searchCompanies(
		
		                @RequestParam String keyword,
		
		                @RequestParam(defaultValue = "0")
		                int page,
		
		                @RequestParam(defaultValue = "10")
		                int size) {
		
		    return ResponseEntity.ok(
		            new ApiResponse<>(
		                    true,
		                    "Search successful",
		                    companyService.searchCompanies(
		                            keyword,
		                            page,
		                            size)));
		}


    @GetMapping("/{companyId}")
    public ResponseEntity<ApiResponse<CompanyResponseDto>>
            getCompanyById(
                    @PathVariable
                    UUID companyId) {

        CompanyResponseDto response =
                companyService.getCompanyById(
                        companyId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Company fetched successfully",
                        response));
    }
    

@PutMapping("/{companyId}")
public ResponseEntity<ApiResponse<CompanyResponseDto>>
        updateCompany(
                @PathVariable UUID companyId,
                @Valid
                
                @RequestBody
                UpdateCompanyRequestDto request) {

    CompanyResponseDto response =
            companyService.updateCompany(
                    companyId,
                    request);

    return ResponseEntity.ok(
            new ApiResponse<>(
                    true,
                    "Company updated successfully",
                    response));
}


@GetMapping("/filter/type")
public ResponseEntity<ApiResponse<Page<CompanyResponseDto>>>
        getCompaniesByType(

                @RequestParam
                CompanyType companyType,

                @RequestParam(defaultValue = "0")
                int page,

                @RequestParam(defaultValue = "10")
                int size) {

    return ResponseEntity.ok(
            new ApiResponse<>(
                    true,
                    "Companies fetched successfully",
                    companyService.getCompaniesByType(
                            companyType,
                            page,
                            size)));
}


@DeleteMapping("/{companyId}")
public ResponseEntity<ApiResponse<String>>
        deleteCompany(
                @PathVariable UUID companyId) {

    companyService.deleteCompany(companyId);

    return ResponseEntity.ok(
            new ApiResponse<>(
                    true,
                    "Company deleted successfully",
                    "SUCCESS"));
}



@GetMapping("/filter/status")
public ResponseEntity<ApiResponse<Page<CompanyResponseDto>>>
        getCompaniesByStatus(

                @RequestParam
                CompanyStatus status,

                @RequestParam(defaultValue = "0")
                int page,

                @RequestParam(defaultValue = "10")
                int size) {

    return ResponseEntity.ok(
            new ApiResponse<>(
                    true,
                    "Companies fetched successfully",
                    companyService.getCompaniesByStatus(
                            status,
                            page,
                            size)));
}

    
    @GetMapping
    public ResponseEntity<ApiResponse<List<CompanyResponseDto>>>
            getAllCompanies() {

        List<CompanyResponseDto> response =
                companyService.getAllCompanies();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Companies fetched successfully",
                        response));
    }
}