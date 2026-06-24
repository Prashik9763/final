package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.dto.request.CreateUserRequestDto;
import com.semiconductor.backend.dto.request.UpdateUserRequestDto;
import com.semiconductor.backend.dto.request.ChangePasswordRequestDto;
import com.semiconductor.backend.dto.response.UserResponseDto;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.enums.UserStatus;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.DepartmentRepository;
import com.semiconductor.backend.repository.RegistrationDraftRepository;
import com.semiconductor.backend.repository.RoleRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.ManufacturerNotificationDispatcher;
import com.semiconductor.backend.service.UserService;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final RegistrationDraftRepository registrationDraftRepository;
    private final PasswordEncoder passwordEncoder;
    private final ManufacturerNotificationDispatcher notificationDispatcher;

    public UserServiceImpl(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            RoleRepository roleRepository,
            DepartmentRepository departmentRepository,
            RegistrationDraftRepository registrationDraftRepository,
            PasswordEncoder passwordEncoder,
            ManufacturerNotificationDispatcher notificationDispatcher) {

        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.roleRepository = roleRepository;
        this.departmentRepository = departmentRepository;
        this.registrationDraftRepository = registrationDraftRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationDispatcher = notificationDispatcher;
    }

    @Override
    public UserResponseDto createUser(
            CreateUserRequestDto request) {

        // ✅ FIX: email duplicate check moved BEFORE setting
        String email = normalizeEmail(request.getEmail());
        String phoneNumber = normalizePhoneNumber(request.getPhoneNumber());

        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("User email already exists");
        }

        if (phoneNumber != null
                && userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new BadRequestException("Phone number already exists");
        }

        Company company =
                companyRepository.findById(
                                request.getCompanyId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Company not found"));

        Role role =
                roleRepository.findById(
                                request.getRoleId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Role not found"));

        Department department = null;

        if (request.getDepartmentId() != null) {

            department =
                    departmentRepository.findById(
                                    request.getDepartmentId())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Department not found"));
        }

        User user = new User();

        user.setCompany(company);
        user.setRole(role);
        user.setDepartment(department);

        user.setFullName(request.getFullName());
        user.setEmail(email);

        user.setPasswordHash(
                passwordEncoder.encode(
                        request.getPassword()));

        user.setPhoneNumber(phoneNumber);

        user.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : UserStatus.ACTIVE);

        User savedUser =
                userRepository.save(user);

        notificationDispatcher.notifyUser(
                savedUser,
                "Account created",
                "Your SemiconHub account is active for " + company.getCompanyName() + ".",
                "ACCOUNT");

        return mapToResponse(savedUser);
    }

    @Override
    public UserResponseDto updateUser(
            UUID userId,
            UpdateUserRequestDto request) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"));

        if (request.getEmail() != null) {
            String email = normalizeEmail(request.getEmail());
            if (email == null || email.isBlank()) {
                throw new BadRequestException("Email is required");
            }

            if (!email.equalsIgnoreCase(user.getEmail())
                    && userRepository.existsByEmail(email)) {

                throw new BadRequestException(
                        "Email already exists");
            }

            user.setEmail(email);
        }
        
        

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }

        if (request.getPhoneNumber() != null) {
            String phoneNumber = normalizePhoneNumber(request.getPhoneNumber());
            String currentPhoneNumber = normalizePhoneNumber(user.getPhoneNumber());

            if (phoneNumber != null
                    && !phoneNumber.equals(currentPhoneNumber)
                    && userRepository.existsByPhoneNumber(phoneNumber)) {
                throw new BadRequestException("Phone number already exists");
            }

            user.setPhoneNumber(phoneNumber);
        }
        
        if (request.getStatus() != null) {
            user.setStatus(
                    request.getStatus());
        }

        if (request.getCompanyId() != null) {

            Company company =
                    companyRepository.findById(
                            request.getCompanyId())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Company not found"));

            user.setCompany(company);
        }

        if (request.getRoleId() != null) {

            Role role =
                    roleRepository.findById(
                            request.getRoleId())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Role not found"));

            user.setRole(role);
        }

        if (request.getDepartmentId() != null) {

            Department department =
                    departmentRepository.findById(
                            request.getDepartmentId())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Department not found"));

            user.setDepartment(department);
        }

        User updatedUser =
                userRepository.save(user);

        notificationDispatcher.notifyUser(
                updatedUser,
                "Profile updated",
                "Your profile details were updated successfully.",
                "ACCOUNT");

        return mapToResponse(updatedUser);
    }

    @Override
    public void deleteUser(UUID userId) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"));

        user.setStatus(UserStatus.INACTIVE);

        userRepository.save(user);
    }

    @Override
    public UserResponseDto getUserById(
            UUID userId) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"));

        return mapToResponse(user);
    }

    @Override
    public List<UserResponseDto> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<UserResponseDto> getPagedUsers(Pageable pageable, UUID companyId, String roleName) {
        return userRepository.findByCompanyAndRoleAndStatus(companyId, roleName, UserStatus.ACTIVE, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public void changePassword(UUID userId, ChangePasswordRequestDto request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Invalid old password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        User updatedUser = userRepository.save(user);
        notificationDispatcher.notifyUser(
                updatedUser,
                "Password changed",
                "Your account password was changed successfully.",
                "SECURITY");
    }

    @Override
    public UserResponseDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return mapToResponse(user);
    }
    
    

    private UserResponseDto mapToResponse(
            User user) {

        UserResponseDto dto =
                new UserResponseDto();

        dto.setUserId(user.getUserId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setStatus(user.getStatus());

        if (user.getCompany() != null) {
            dto.setCompanyId(
                    user.getCompany().getCompanyId());

            dto.setCompanyName(
                    user.getCompany().getCompanyName());
        }

        if (user.getRole() != null) {
            dto.setRoleId(
                    user.getRole().getRoleId());
        }

        dto.setRoleName(
                resolveEffectiveRole(user));

        dto.setRole(
                resolveEffectiveRole(user));

        if (user.getDepartment() != null) {

            dto.setDepartmentId(
                    user.getDepartment()
                            .getDepartmentId());

            dto.setDepartmentName(
                    user.getDepartment()
                            .getDepartmentName());
        }

        return dto;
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

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private String normalizePhoneNumber(String phoneNumber) {
        if (phoneNumber == null) {
            return null;
        }

        String trimmed = phoneNumber.trim();
        if (trimmed.isEmpty()) {
            return null;
        }

        return trimmed.replaceAll("[^0-9+]", "");
    }
}
