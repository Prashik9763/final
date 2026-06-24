package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateCompanyRequestDto;
import com.semiconductor.backend.dto.request.UpdateCompanyRequestDto;
import com.semiconductor.backend.dto.response.CompanyResponseDto;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.enums.CompanyStatus;
import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.service.CompanyService;

import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.BadRequestException;

import org.springframework.data.domain.Sort;
@Service
@Transactional
public class CompanyServiceImpl
        implements CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyServiceImpl(
            CompanyRepository companyRepository) {

        this.companyRepository = companyRepository;
    }
    
		
		@Override
		public Page<CompanyResponseDto> getCompanies(
		        int page,
		        int size) {
		
		    Pageable pageable =
		            PageRequest.of(page, size);
		
		    return companyRepository
		            .findAll(pageable)
		            .map(this::mapToResponse);
		}

	

@Override
public Page<CompanyResponseDto> getCompanies(
        int page,
        int size,
        String sortBy,
        String direction) {

    Sort sort =
            direction.equalsIgnoreCase("desc")
            ?
            Sort.by(sortBy).descending()
            :
            Sort.by(sortBy).ascending();

    Pageable pageable =
            PageRequest.of(
                    page,
                    size,
                    sort);

    return companyRepository
            .findAll(pageable)
            .map(this::mapToResponse);
}



    @Override
    public CompanyResponseDto createCompany(
            CreateCompanyRequestDto request) {

        Company company = new Company();

        company.setCompanyName(
                request.getCompanyName());

        company.setCompanyType(
                request.getCompanyType());

        company.setIndustry(
                request.getIndustry());

        company.setGstNumber(
                request.getGstNumber());

        company.setEmail(
                request.getEmail());

        company.setContactNumber(
                request.getContactNumber());

        company.setAddress(
                request.getAddress());

        company.setCountry(
                request.getCountry());

        company.setStatus(
                CompanyStatus.ACTIVE);
        
        if (companyRepository.existsByEmail(
                request.getEmail())) {

            throw new BadRequestException(
                    "Company email already exists");
        }
        
        if (request.getGstNumber() != null
                && companyRepository.existsByGstNumber(
                        request.getGstNumber())) {

            throw new BadRequestException(
                    "GST number already exists");
        }
        
        



        Company savedCompany =
                companyRepository.save(company);
        

        return mapToResponse(savedCompany);
    }
    
    

@Override
public CompanyResponseDto updateCompany(
        UUID companyId,
        UpdateCompanyRequestDto request) {

    Company company =
            companyRepository.findById(companyId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Company not found"));

    if (request.getCompanyName() != null) {
        company.setCompanyName(
                request.getCompanyName());
    }

    if (request.getCompanyType() != null) {
        company.setCompanyType(
            CompanyType.valueOf(request.getCompanyType().toUpperCase())
        );
    }


    if (request.getIndustry() != null) {
        company.setIndustry(
                request.getIndustry());
    }

    if (request.getEmail() != null) {

        if (!request.getEmail()
                .equalsIgnoreCase(
                        company.getEmail())
                &&
                companyRepository.existsByEmail(
                        request.getEmail())) {

            throw new BadRequestException(
                    "Company email already exists");
        }

        company.setEmail(
                request.getEmail());
    }

    if (request.getContactNumber() != null) {
        company.setContactNumber(
                request.getContactNumber());
    }

    if (request.getAddress() != null) {
        company.setAddress(
                request.getAddress());
    }

    if (request.getCountry() != null) {
        company.setCountry(
                request.getCountry());
    }

    Company updatedCompany =
            companyRepository.save(company);

    return mapToResponse(
            updatedCompany);
}


    
    @Override
    public CompanyResponseDto getCompanyById(
            UUID companyId) {

        Company company =
                companyRepository.findById(companyId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Company not found"));

        return mapToResponse(company);
    }
    
    @Override
    public Page<CompanyResponseDto> searchCompanies(
            String keyword,
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(page, size);

        return companyRepository
                .findByCompanyNameContainingIgnoreCase(
                        keyword,
                        pageable)
                .map(this::mapToResponse);
    }

    @Override
    public List<CompanyResponseDto>
            getAllCompanies() {

        return companyRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

@Override
public Page<CompanyResponseDto> getCompaniesByType(
        CompanyType companyType,
        int page,
        int size) {

    Pageable pageable =
            PageRequest.of(page, size);

    return companyRepository
            .findByCompanyType(
                    companyType,
                    pageable)
            .map(this::mapToResponse);
}

@Override
public Page<CompanyResponseDto> getCompaniesByStatus(
        CompanyStatus status,
        int page,
        int size) {

    Pageable pageable =
            PageRequest.of(page, size);

    return companyRepository
            .findByStatus(
                    status,
                    pageable)
            .map(this::mapToResponse);
}


@Override
public void deleteCompany(
        UUID companyId) {

    Company company =
            companyRepository.findById(companyId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Company not found"));

    company.setStatus(
            CompanyStatus.INACTIVE);

    companyRepository.save(company);
}





    private CompanyResponseDto mapToResponse(
            Company company) {

        CompanyResponseDto dto =
                new CompanyResponseDto();

        dto.setCompanyId(
                company.getCompanyId());

        dto.setCompanyName(
                company.getCompanyName());

        dto.setCompanyType(
                company.getCompanyType());

        dto.setIndustry(
                company.getIndustry());

        dto.setGstNumber(
                company.getGstNumber());

        dto.setEmail(
                company.getEmail());

        dto.setContactNumber(
                company.getContactNumber());

        dto.setAddress(
                company.getAddress());

        dto.setCountry(
                company.getCountry());

        dto.setStatus(
                company.getStatus());

        return dto;
    }
    
    @Override
    public CompanyResponseDto getCompanyByEmail(
            String email) {

        Company company =
                companyRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Company not found"));

        return mapToResponse(company);
    }
}

