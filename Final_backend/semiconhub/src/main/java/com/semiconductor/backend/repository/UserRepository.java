package com.semiconductor.backend.repository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.UserStatus;

public interface UserRepository
        extends JpaRepository<User, UUID> {
	
    @Query("""
            SELECT u FROM User u
            LEFT JOIN FETCH u.role
            LEFT JOIN FETCH u.company
            LEFT JOIN FETCH u.department
            WHERE LOWER(u.email) = LOWER(:email)
            """)
    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    @Query("SELECT u FROM User u WHERE " +
           "(:companyId IS NULL OR u.company.companyId = :companyId) AND " +
           "(:roleName IS NULL OR u.role.roleName = :roleName) AND " +
           "u.status = :status")
    Page<User> findByCompanyAndRoleAndStatus(
            UUID companyId,
            String roleName,
            UserStatus status,
            Pageable pageable);

    List<User> findByCompany_CompanyIdAndStatus(
            UUID companyId,
            UserStatus status);
}
