package com.semiconductor.backend.serviceimpl;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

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
import com.semiconductor.backend.service.DepartmentService;

import org.springframework.transaction.annotation.Transactional;



@Service
@Transactional
public class DepartmentServiceImpl
        implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    private final CompanyRepository companyRepository;

    public DepartmentServiceImpl(
            DepartmentRepository departmentRepository,
            CompanyRepository companyRepository) {

        this.departmentRepository = departmentRepository;
        this.companyRepository = companyRepository;
    }

    @Override
    public DepartmentResponseDto createDepartment(
            CreateDepartmentRequestDto request) {

        Company company =
                companyRepository.findById(
                        request.getCompanyId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Company not found"));

        if (departmentRepository
                .existsByDepartmentNameAndCompany_CompanyId(
                        request.getDepartmentName(),
                        request.getCompanyId())) {

            throw new BadRequestException(
                    "Department already exists in company");
        }

        Department department =
                new Department();

        department.setDepartmentName(
                request.getDepartmentName());

        department.setDescription(
                request.getDescription());

        department.setCompany(
                company);

        department.setStatus(
                Status.ACTIVE);

        Department savedDepartment =
                departmentRepository.save(
                        department);

        return mapToResponse(
                savedDepartment);
    }

    @Override
    public DepartmentResponseDto updateDepartment(
            UUID departmentId,
            UpdateDepartmentRequestDto request) {

        Department department =
                departmentRepository.findById(
                        departmentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Department not found"));

        if (request.getDepartmentName() != null) {

            boolean exists =
                    departmentRepository
                            .existsByDepartmentNameAndCompany_CompanyId(
                                    request.getDepartmentName(),
                                    department.getCompany()
                                            .getCompanyId());

            if (exists &&
                    !request.getDepartmentName()
                            .equalsIgnoreCase(
                                    department.getDepartmentName())) {

                throw new BadRequestException(
                        "Department already exists in company");
            }

            department.setDepartmentName(
                    request.getDepartmentName());
        }

        if (request.getDescription() != null) {

            department.setDescription(
                    request.getDescription());
        }

        Department updatedDepartment =
                departmentRepository.save(
                        department);

        return mapToResponse(
                updatedDepartment);
    }

    @Override
    public DepartmentResponseDto getDepartmentById(
            UUID departmentId) {

        Department department =
                departmentRepository.findById(
                        departmentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Department not found"));

        return mapToResponse(
                department);
    }


@Override
public List<DepartmentResponseDto>
        getAllDepartments() {

    return departmentRepository
            .findByStatus(Status.ACTIVE)
            .stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
}


    @Override
    public void deleteDepartment(
            UUID departmentId) {

        Department department =
                departmentRepository.findById(
                        departmentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Department not found"));

        department.setStatus(
                Status.INACTIVE);

        departmentRepository.save(
                department);
    }

    private DepartmentResponseDto mapToResponse(
            Department department) {

        DepartmentResponseDto dto =
                new DepartmentResponseDto();

        dto.setDepartmentId(
                department.getDepartmentId());

        dto.setDepartmentName(
                department.getDepartmentName());

        dto.setDescription(
                department.getDescription());

        dto.setCompanyId(
                department.getCompany()
                        .getCompanyId());

        dto.setCompanyName(
                department.getCompany()
                        .getCompanyName());

        return dto;
    }
    
    @Override
    public Page<DepartmentResponseDto> getDepartments(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort =
                direction.equalsIgnoreCase("desc")
                        ? Sort.by(sortBy).descending()
                        : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        sort);

        return departmentRepository
                .findAll(pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<DepartmentResponseDto> getDepartmentsByCompany(
            UUID companyId,
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(
                        page,
                        size);

        return departmentRepository
                .findByCompany_CompanyId(
                        companyId,
                        pageable)
                .map(this::mapToResponse);
    }
}