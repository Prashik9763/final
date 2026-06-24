package com.semiconductor.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.enums.Status;

public interface DepartmentRepository
        extends JpaRepository<Department, UUID> {
	boolean existsByDepartmentNameAndCompany_CompanyId(
	        String departmentName,
	        UUID companyId);
	
	Page<Department> findByCompany_CompanyId(
	        UUID companyId,
	        Pageable pageable);
	
	List<Department> findByStatus(Status status);

Optional<Department>
findByDepartmentIdAndStatus(
        UUID departmentId,
        Status status);





}