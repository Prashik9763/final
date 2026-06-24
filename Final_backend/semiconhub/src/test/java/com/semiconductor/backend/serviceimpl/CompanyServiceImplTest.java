package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateCompanyRequestDto;
import com.semiconductor.backend.dto.request.UpdateCompanyRequestDto;
import com.semiconductor.backend.dto.response.CompanyResponseDto;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.enums.CompanyStatus;
import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.serviceimpl.CompanyServiceImpl;

@ExtendWith(MockitoExtension.class)
class CompanyServiceImplTest {

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private CompanyServiceImpl companyService;

    @Test
    void createCompany_ShouldReturnCompanyResponse() {

        CreateCompanyRequestDto request =
                new CreateCompanyRequestDto();

        request.setCompanyName("Intel");
        request.setCompanyType(
                CompanyType.MANUFACTURER);
        request.setEmail("intel@test.com");

        Company company =
                new Company();

        company.setCompanyId(
                UUID.randomUUID());
        company.setCompanyName("Intel");
        company.setCompanyType(
                CompanyType.MANUFACTURER);
        company.setEmail("intel@test.com");
        company.setStatus(
                CompanyStatus.ACTIVE);

        when(companyRepository.existsByEmail(
                "intel@test.com"))
                .thenReturn(false);

        when(companyRepository.save(any(
                Company.class)))
                .thenReturn(company);

        CompanyResponseDto response =
                companyService.createCompany(
                        request);

        assertNotNull(response);

        assertEquals(
                "Intel",
                response.getCompanyName());

        verify(companyRepository)
                .save(any(
                        Company.class));
    }

    @Test
    void createCompany_WhenEmailExists_ShouldThrowException() {

        CreateCompanyRequestDto request =
                new CreateCompanyRequestDto();

        request.setEmail(
                "intel@test.com");

        when(companyRepository.existsByEmail(
                "intel@test.com"))
                .thenReturn(true);

        assertThrows(
                BadRequestException.class,
                () -> companyService.createCompany(
                        request));
    }

    @Test
    void getCompanyById_ShouldReturnCompany() {

        UUID companyId =
                UUID.randomUUID();

        Company company =
                new Company();

        company.setCompanyId(companyId);
        company.setCompanyName("Intel");

        when(companyRepository.findById(
                companyId))
                .thenReturn(
                        Optional.of(company));

        CompanyResponseDto response =
                companyService.getCompanyById(
                        companyId);

        assertNotNull(response);

        assertEquals(
                "Intel",
                response.getCompanyName());
    }

    @Test
    void getCompanyById_WhenNotFound_ShouldThrowException() {

        UUID companyId =
                UUID.randomUUID();

        when(companyRepository.findById(
                companyId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> companyService.getCompanyById(
                        companyId));
    }

    @Test
    void deleteCompany_ShouldSetInactiveStatus() {

        UUID companyId =
                UUID.randomUUID();

        Company company =
                new Company();

        company.setCompanyId(
                companyId);

        company.setStatus(
                CompanyStatus.ACTIVE);

        when(companyRepository.findById(
                companyId))
                .thenReturn(
                        Optional.of(company));

        companyService.deleteCompany(
                companyId);

        assertEquals(
                CompanyStatus.INACTIVE,
                company.getStatus());

        verify(companyRepository)
                .save(company);
    }

    @Test
    void updateCompany_ShouldUpdateFields() {

        UUID companyId =
                UUID.randomUUID();

        Company company =
                new Company();

        company.setCompanyId(
                companyId);

        company.setCompanyName(
                "Old Name");

        company.setEmail(
                "old@test.com");

        UpdateCompanyRequestDto request =
                new UpdateCompanyRequestDto();

        request.setCompanyName(
                "New Name");

        when(companyRepository.findById(
                companyId))
                .thenReturn(
                        Optional.of(company));

        when(companyRepository.save(
                any(Company.class)))
                .thenReturn(company);

        CompanyResponseDto response =
                companyService.updateCompany(
                        companyId,
                        request);

        assertEquals(
                "New Name",
                response.getCompanyName());
    }
}