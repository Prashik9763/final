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
import com.semiconductor.backend.dto.request.CreateDepartmentRequestDto;
import com.semiconductor.backend.dto.request.UpdateDepartmentRequestDto;
import com.semiconductor.backend.dto.response.DepartmentResponseDto;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.DepartmentRepository;
import com.semiconductor.backend.serviceimpl.DepartmentServiceImpl;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceImplTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private DepartmentServiceImpl service;

    @Test
    void createDepartment_ShouldReturnResponse() {

        UUID companyId = UUID.randomUUID();

        CreateDepartmentRequestDto request =
                new CreateDepartmentRequestDto();

        request.setCompanyId(companyId);
        request.setDepartmentName("R&D");
        request.setDescription("Research");

        Company company = new Company();
        company.setCompanyId(companyId);
        company.setCompanyName("Intel");

        Department department = new Department();
        department.setDepartmentId(UUID.randomUUID());
        department.setDepartmentName("R&D");
        department.setDescription("Research");
        department.setCompany(company);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(departmentRepository
                .existsByDepartmentNameAndCompany_CompanyId(
                        "R&D",
                        companyId))
                .thenReturn(false);

        when(departmentRepository.save(any(Department.class)))
                .thenReturn(department);

        DepartmentResponseDto response =
                service.createDepartment(request);

        assertNotNull(response);
        assertEquals(
                "R&D",
                response.getDepartmentName());
    }

    @Test
    void createDepartment_WhenCompanyNotFound_ShouldThrowException() {

        UUID companyId = UUID.randomUUID();

        CreateDepartmentRequestDto request =
                new CreateDepartmentRequestDto();

        request.setCompanyId(companyId);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createDepartment(request));
    }

    @Test
    void createDepartment_WhenDepartmentExists_ShouldThrowException() {

        UUID companyId = UUID.randomUUID();

        CreateDepartmentRequestDto request =
                new CreateDepartmentRequestDto();

        request.setCompanyId(companyId);
        request.setDepartmentName("R&D");

        Company company = new Company();
        company.setCompanyId(companyId);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(departmentRepository
                .existsByDepartmentNameAndCompany_CompanyId(
                        "R&D",
                        companyId))
                .thenReturn(true);

        assertThrows(
                BadRequestException.class,
                () -> service.createDepartment(request));
    }

    @Test
    void getDepartmentById_ShouldReturnResponse() {

        UUID departmentId = UUID.randomUUID();

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Intel");

        Department department = new Department();
        department.setDepartmentId(departmentId);
        department.setCompany(company);

        when(departmentRepository.findById(departmentId))
                .thenReturn(Optional.of(department));

        DepartmentResponseDto response =
                service.getDepartmentById(departmentId);

        assertNotNull(response);
        assertEquals(
                departmentId,
                response.getDepartmentId());
    }

    @Test
    void getDepartmentById_WhenNotFound_ShouldThrowException() {

        UUID departmentId = UUID.randomUUID();

        when(departmentRepository.findById(departmentId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getDepartmentById(departmentId));
    }

    @Test
    void updateDepartment_ShouldUpdateFields() {

        UUID departmentId = UUID.randomUUID();

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());

        Department department = new Department();
        department.setDepartmentId(departmentId);
        department.setDepartmentName("OLD");
        department.setCompany(company);

        UpdateDepartmentRequestDto request =
                new UpdateDepartmentRequestDto();

        request.setDepartmentName("NEW");
        request.setDescription("Updated");

        when(departmentRepository.findById(departmentId))
                .thenReturn(Optional.of(department));

        when(departmentRepository
                .existsByDepartmentNameAndCompany_CompanyId(
                        "NEW",
                        company.getCompanyId()))
                .thenReturn(false);

        when(departmentRepository.save(any(Department.class)))
                .thenReturn(department);

        DepartmentResponseDto response =
                service.updateDepartment(
                        departmentId,
                        request);

        assertEquals(
                "NEW",
                response.getDepartmentName());
    }

    @Test
    void deleteDepartment_ShouldSetInactiveStatus() {

        UUID departmentId = UUID.randomUUID();

        Department department = new Department();
        department.setDepartmentId(departmentId);
        department.setStatus(Status.ACTIVE);

        when(departmentRepository.findById(departmentId))
                .thenReturn(Optional.of(department));

        service.deleteDepartment(departmentId);

        assertEquals(
                Status.INACTIVE,
                department.getStatus());

        verify(departmentRepository)
                .save(department);
    }

    @Test
    void getAllDepartments_ShouldReturnList() {

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());

        Department department = new Department();
        department.setDepartmentId(UUID.randomUUID());
        department.setCompany(company);

        when(departmentRepository.findByStatus(com.semiconductor.backend.enums.Status.ACTIVE))
                .thenReturn(
                        java.util.List.of(department));

        assertEquals(
                1,
                service.getAllDepartments().size());
    }
}