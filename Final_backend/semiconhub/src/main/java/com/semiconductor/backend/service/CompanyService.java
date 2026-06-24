package com.semiconductor.backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.enums.CompanyStatus;
import com.semiconductor.backend.dto.request.CreateCompanyRequestDto;
import com.semiconductor.backend.dto.request.UpdateCompanyRequestDto;
import com.semiconductor.backend.dto.response.CompanyResponseDto;

public interface CompanyService {

    CompanyResponseDto createCompany(
            CreateCompanyRequestDto request);

    CompanyResponseDto getCompanyById(
            UUID companyId);

    List<CompanyResponseDto> getAllCompanies();

    CompanyResponseDto updateCompany(
            UUID companyId,
            
       
            UpdateCompanyRequestDto request);
    
    
    Page<CompanyResponseDto> getCompanies(
            int page,
            int size
           );
    
    Page<CompanyResponseDto> getCompanies(
            int page,
            int size,
            String sortBy,
            String direction);

    Page<CompanyResponseDto> searchCompanies(
            String keyword,
            int page,
            int size);
    
    Page<CompanyResponseDto> getCompaniesByType(
            CompanyType companyType,
            int page,
            int size);

    Page<CompanyResponseDto> getCompaniesByStatus(
            CompanyStatus status,
            int page,
            int size);
    
    void deleteCompany(UUID companyId);
    
    CompanyResponseDto getCompanyByEmail(
            String email);
}