package com.semiconductor.backend.security;

import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.repository.RegistrationDraftRepository;
import com.semiconductor.backend.repository.UserRepository;


@Service
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;
    private final RegistrationDraftRepository registrationDraftRepository;

    public CustomUserDetailsService(
            UserRepository userRepository,
            RegistrationDraftRepository registrationDraftRepository) {

        this.userRepository = userRepository;
        this.registrationDraftRepository = registrationDraftRepository;
    }

    @Override
    
    public UserDetails loadUserByUsername(
            String email)
            throws UsernameNotFoundException {

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new UsernameNotFoundException(
                                        "User not found"));

        String effectiveRole =
                resolveSecurityRole(
                        resolveEffectiveRole(user));

        String securityRole =
                effectiveRole == null || effectiveRole.isBlank()
                        ? "ADMIN"
                        : effectiveRole;

        return org.springframework.security.core.userdetails.User
                .builder()
                .username(user.getEmail())
                .password(user.getPasswordHash())
                .roles(securityRole)
                .build();
    }

    private String resolveEffectiveRole(
            User user) {

        String assignedRole =
                user.getRole() != null
                        ? user.getRole().getRoleName()
                        : null;

        if (assignedRole == null) {
            return resolveRoleFromCompanyType(
                    user.getCompany());
        }

        if ("MANUFACTURER".equalsIgnoreCase(assignedRole)
                && user.getDepartment() != null) {
            return resolveManufacturerRoleFromDepartment(
                    user.getDepartment());
        }

        if (!"ADMIN".equalsIgnoreCase(assignedRole)) {
            return assignedRole;
        }

        if (registrationDraftRepository.existsByFinalUserId(
                user.getUserId())) {
            return resolveRoleFromCompanyType(
                    user.getCompany());
        }

        return assignedRole;
    }

    private String resolveRoleFromCompanyType(
            Company company) {

        CompanyType companyType =
                company != null
                        ? company.getCompanyType()
                        : null;

        if (companyType == null) {
            return "ADMIN";
        }

        return switch (companyType) {
            case BUYER -> "BUYER";
            case MANUFACTURER -> "MANUFACTURER";
            case DISTRIBUTOR -> "DISTRIBUTOR";
            case DESIGN -> "DESIGN_HOUSE";
        };
    }

    private String resolveManufacturerRoleFromDepartment(
            Department department) {

        String departmentName =
                department.getDepartmentName() == null
                        ? ""
                        : department.getDepartmentName().toUpperCase();

        if (departmentName.contains("PRODUCTION")) {
            return "Production Manager";
        }

        if (departmentName.contains("QUALITY")) {
            return "Quality Inspector";
        }

        if (departmentName.contains("SALES")) {
            return "Sales Executive";
        }

        return "MANUFACTURER";
    }

    private String resolveSecurityRole(
            String roleName) {

        String normalized =
                roleName == null ? "" : roleName.toUpperCase();

        if (normalized.contains("PRODUCTION")
                || normalized.contains("QUALITY")
                || normalized.contains("SALES")
                || normalized.contains("DEPARTMENT")) {
            return "MANUFACTURER";
        }

        if (normalized.contains("DESIGN")
                || normalized.contains("PROJECT")) {
            return "DESIGN_HOUSE";
        }

        if (normalized.contains("BUYER")
                || normalized.contains("PROCUREMENT")) {
            return "BUYER";
        }

        return normalized.isBlank() ? "ADMIN" : roleName;
    }
}
