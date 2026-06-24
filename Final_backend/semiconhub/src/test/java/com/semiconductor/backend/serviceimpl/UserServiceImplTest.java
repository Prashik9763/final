package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateUserRequestDto;
import com.semiconductor.backend.dto.request.UpdateUserRequestDto;
import com.semiconductor.backend.dto.response.UserResponseDto;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.UserStatus;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.DepartmentRepository;
import com.semiconductor.backend.repository.RoleRepository;
import com.semiconductor.backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl service;


@Test
    void createUser_ShouldReturnResponse() {

        UUID companyId = UUID.randomUUID();
        UUID roleId = UUID.randomUUID();
        UUID departmentId = UUID.randomUUID();

        CreateUserRequestDto request =
                new CreateUserRequestDto();

        request.setCompanyId(companyId);
        request.setRoleId(roleId);
        request.setDepartmentId(departmentId);
        request.setFullName("Avani");
        request.setEmail("test@test.com");
        request.setPassword("123");
        request.setPhoneNumber("9999999999");

        Company company = new Company();
        company.setCompanyId(companyId);
        company.setCompanyName("Intel");

        Role role = new Role();
        role.setRoleId(roleId);
        role.setRoleName("Admin");

        Department department = new Department();
        department.setDepartmentId(departmentId);
        department.setDepartmentName("IT");

        User user = buildUser();

        when(userRepository.existsByEmail(
                request.getEmail()))
                .thenReturn(false);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(roleRepository.findById(roleId))
                .thenReturn(Optional.of(role));

        when(departmentRepository.findById(departmentId))
                .thenReturn(Optional.of(department));

        when(passwordEncoder.encode("123"))
                .thenReturn("hashed");

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        UserResponseDto response =
                service.createUser(request);

        assertNotNull(response);

        verify(userRepository)
                .save(any(User.class));
    }

    @Test
    void createUser_WhenCompanyNotFound_ShouldThrowException() {

        CreateUserRequestDto request =
                new CreateUserRequestDto();

        request.setEmail("test@test.com");

        UUID companyId = UUID.randomUUID();
        request.setCompanyId(companyId);

        when(userRepository.existsByEmail(
                request.getEmail()))
                .thenReturn(false);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createUser(request));
    }

    @Test
    void createUser_WhenRoleNotFound_ShouldThrowException() {

        UUID companyId = UUID.randomUUID();
        UUID roleId = UUID.randomUUID();

        CreateUserRequestDto request =
                new CreateUserRequestDto();

        request.setEmail("test@test.com");
        request.setCompanyId(companyId);
        request.setRoleId(roleId);

        Company company = new Company();

        when(userRepository.existsByEmail(
                request.getEmail()))
                .thenReturn(false);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(roleRepository.findById(roleId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createUser(request));
    }

    @Test
    void createUser_WhenDepartmentNotFound_ShouldThrowException() {

        UUID companyId = UUID.randomUUID();
        UUID roleId = UUID.randomUUID();
        UUID departmentId = UUID.randomUUID();

        CreateUserRequestDto request =
                new CreateUserRequestDto();

        request.setEmail("test@test.com");
        request.setCompanyId(companyId);
        request.setRoleId(roleId);
        request.setDepartmentId(departmentId);

        Company company = new Company();
        Role role = new Role();

        when(userRepository.existsByEmail(
                request.getEmail()))
                .thenReturn(false);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(roleRepository.findById(roleId))
                .thenReturn(Optional.of(role));

        when(departmentRepository.findById(
                departmentId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createUser(request));
    }

    @Test
    void createUser_WhenEmailExists_ShouldThrowException() {

        CreateUserRequestDto request =
                new CreateUserRequestDto();

        request.setEmail("test@test.com");

        when(userRepository.existsByEmail(
                "test@test.com"))
                .thenReturn(true);

        assertThrows(
                BadRequestException.class,
                () -> service.createUser(request));
    }


@Test
    void getUserById_ShouldReturnResponse() {

        UUID userId = UUID.randomUUID();

        User user = buildUser();
        user.setUserId(userId);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        UserResponseDto response =
                service.getUserById(userId);

        assertNotNull(response);

        assertEquals(
                userId,
                response.getUserId());
    }

    @Test
    void getUserById_WhenNotFound_ShouldThrowException() {

        UUID userId = UUID.randomUUID();

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getUserById(userId));
    }

    @Test
    void getAllUsers_ShouldReturnList() {

        when(userRepository.findAll())
                .thenReturn(List.of(buildUser()));

        List<UserResponseDto> response =
                service.getAllUsers();

        assertEquals(
                1,
                response.size());
    }
@Test
    void updateUser_ShouldUpdateFields() {

        UUID userId = UUID.randomUUID();

        User user = buildUser();
        user.setUserId(userId);

        UUID companyId = UUID.randomUUID();
        UUID roleId = UUID.randomUUID();
        UUID departmentId = UUID.randomUUID();

        Company company = new Company();
        company.setCompanyId(companyId);
        company.setCompanyName("Updated Company");

        Role role = new Role();
        role.setRoleId(roleId);
        role.setRoleName("Manager");

        Department department = new Department();
        department.setDepartmentId(departmentId);
        department.setDepartmentName("HR");

        UpdateUserRequestDto request =
                new UpdateUserRequestDto();

        request.setFullName("Updated User");
        request.setEmail("updated@test.com");
        request.setPhoneNumber("8888888888");
        request.setCompanyId(companyId);
        request.setRoleId(roleId);
        request.setDepartmentId(departmentId);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(userRepository.existsByEmail(
                "updated@test.com"))
                .thenReturn(false);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(roleRepository.findById(roleId))
                .thenReturn(Optional.of(role));

        when(departmentRepository.findById(departmentId))
                .thenReturn(Optional.of(department));

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        UserResponseDto response =
                service.updateUser(userId, request);

        assertEquals(
                "Updated User",
                response.getFullName());

        assertEquals(
                "updated@test.com",
                response.getEmail());
    }

    @Test
    void updateUser_WhenUserNotFound_ShouldThrowException() {

        UUID userId = UUID.randomUUID();

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.updateUser(
                        userId,
                        new UpdateUserRequestDto()));
    }

    @Test
    void updateUser_WhenEmailAlreadyExists_ShouldThrowException() {

        UUID userId = UUID.randomUUID();

        User user = buildUser();
        user.setUserId(userId);

        UpdateUserRequestDto request =
                new UpdateUserRequestDto();

        request.setEmail("existing@test.com");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(userRepository.existsByEmail(
                "existing@test.com"))
                .thenReturn(true);

        assertThrows(
                BadRequestException.class,
                () -> service.updateUser(
                        userId,
                        request));
    }


@Test
    void deleteUser_ShouldSetInactiveStatus() {

        UUID userId = UUID.randomUUID();

        User user = buildUser();
        user.setUserId(userId);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        service.deleteUser(userId);

        assertEquals(
                UserStatus.INACTIVE,
                user.getStatus());

        verify(userRepository)
                .save(user);
    }

    @Test
    void deleteUser_WhenNotFound_ShouldThrowException() {

        UUID userId = UUID.randomUUID();

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteUser(userId));
    }


private User buildUser() {

        Company company = new Company();
        company.setCompanyId(UUID.randomUUID());
        company.setCompanyName("Intel");

        Role role = new Role();
        role.setRoleId(UUID.randomUUID());
        role.setRoleName("Admin");

        Department department = new Department();
        department.setDepartmentId(UUID.randomUUID());
        department.setDepartmentName("IT");

        User user = new User();

        user.setUserId(UUID.randomUUID());
        user.setFullName("Avani");
        user.setEmail("avani@test.com");
        user.setPhoneNumber("9999999999");
        user.setStatus(UserStatus.ACTIVE);

        user.setCompany(company);
        user.setRole(role);
        user.setDepartment(department);

        return user;
    }
}