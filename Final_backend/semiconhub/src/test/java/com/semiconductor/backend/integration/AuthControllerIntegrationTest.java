package com.semiconductor.backend.integration;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.RegistrationDraft;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;

import com.semiconductor.backend.enums.CompanyStatus;
import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.enums.RegistrationDraftStatus;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.enums.UserStatus;

import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.RefreshTokenRepository;
import com.semiconductor.backend.repository.RegistrationDraftRepository;
import com.semiconductor.backend.repository.RoleRepository;
import com.semiconductor.backend.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private RegistrationDraftRepository registrationDraftRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void contextLoads() {
    }

    @Test
    void loginApiShouldExecute() throws Exception {

        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();
        companyRepository.deleteAll();

        Role role = new Role();
        role.setRoleName("ADMIN");
        role.setRoleDescription("System Administrator");
        role.setStatus(Status.ACTIVE);

        role = roleRepository.save(role);

        Company company = new Company();
        company.setCompanyName("Semicon Test Company");
        company.setCompanyType(
                CompanyType.MANUFACTURER);
        company.setStatus(
                CompanyStatus.ACTIVE);

        company = companyRepository.save(company);

        User user = new User();

        user.setFullName(
                "Admin User");

        user.setEmail(
                "admin@semicon.com");

        user.setPasswordHash(
                passwordEncoder.encode(
                        "admin123"));

        user.setRole(role);

        user.setCompany(company);

        user.setStatus(
                UserStatus.ACTIVE);

        userRepository.save(user);

        String requestBody = """
                {
                    "email":"admin@semicon.com",
                    "password":"admin123"
                }
                """;

        mockMvc.perform(
                post("/api/v1/auth/login")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk());
    }

    @Test
    void platformMetricsShouldCountOrganizationsNotSubroleUsers() throws Exception {

        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
        registrationDraftRepository.deleteAll();
        roleRepository.deleteAll();
        companyRepository.deleteAll();

        Role manufacturerRole = saveRole("MANUFACTURER");
        Role designHouseRole = saveRole("DESIGN_HOUSE");
        Role designEngineerRole = saveRole("DESIGN_ENGINEER");
        Role projectCoordinatorRole = saveRole("PROJECT_COORDINATOR");

        Company manufacturer = saveCompany(
                "One Manufacturer",
                "manufacturer@example.com",
                "MFG-GST-1",
                CompanyType.MANUFACTURER);
        User manufacturerAdmin = saveUser(
                manufacturer,
                manufacturerRole,
                "Manufacturer Admin",
                "manufacturer.admin@example.com");
        saveApprovedDraft(
                manufacturer,
                manufacturerAdmin,
                CompanyType.MANUFACTURER);

        Company designCompany = saveCompany(
                "One Design Company",
                "design@example.com",
                "DES-GST-1",
                CompanyType.DESIGN);
        User designAdmin = saveUser(
                designCompany,
                designHouseRole,
                "Design Admin",
                "design.admin@example.com");
        saveApprovedDraft(
                designCompany,
                designAdmin,
                CompanyType.DESIGN);

        saveUser(
                designCompany,
                designEngineerRole,
                "Design Engineer",
                "design.engineer@example.com");
        saveUser(
                designCompany,
                projectCoordinatorRole,
                "Project Coordinator",
                "project.coordinator@example.com");

        Company designEngineerRegistration = saveCompany(
                "One Design Company",
                "design.engineer.registration@example.com",
                "DES-GST-2",
                CompanyType.DESIGN);
        User designEngineerRegistrationUser = saveUser(
                designEngineerRegistration,
                designEngineerRole,
                "Design Engineer Registration",
                "design.engineer.registration.user@example.com");
        saveApprovedDraft(
                designEngineerRegistration,
                designEngineerRegistrationUser,
                CompanyType.DESIGN);

        Company projectCoordinatorRegistration = saveCompany(
                "One Design Company",
                "project.coordinator.registration@example.com",
                "DES-GST-3",
                CompanyType.DESIGN);
        User projectCoordinatorRegistrationUser = saveUser(
                projectCoordinatorRegistration,
                projectCoordinatorRole,
                "Project Coordinator Registration",
                "project.coordinator.registration.user@example.com");
        saveApprovedDraft(
                projectCoordinatorRegistration,
                projectCoordinatorRegistrationUser,
                CompanyType.DESIGN);

        mockMvc.perform(get("/api/v1/auth/platform-metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.manufacturers", is(1)))
                .andExpect(jsonPath("$.data.designPartners", is(1)));
    }

    private Role saveRole(String roleName) {
        Role role = new Role();
        role.setRoleName(roleName);
        role.setRoleDescription(roleName + " access");
        role.setStatus(Status.ACTIVE);
        return roleRepository.save(role);
    }

    private Company saveCompany(
            String companyName,
            String email,
            String gstNumber,
            CompanyType companyType) {

        Company company = new Company();
        company.setCompanyName(companyName);
        company.setCompanyType(companyType);
        company.setEmail(email);
        company.setGstNumber(gstNumber);
        company.setStatus(CompanyStatus.ACTIVE);
        return companyRepository.save(company);
    }

    private User saveUser(
            Company company,
            Role role,
            String fullName,
            String email) {

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("admin123"));
        user.setCompany(company);
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        return userRepository.save(user);
    }

    private RegistrationDraft saveApprovedDraft(
            Company company,
            User user,
            CompanyType companyType) {

        RegistrationDraft draft = new RegistrationDraft();
        draft.setCompanyName(company.getCompanyName());
        draft.setCompanyEmail(company.getEmail());
        draft.setCompanyType(companyType);
        draft.setStatus(RegistrationDraftStatus.APPROVED);
        draft.setSubmittedAt(LocalDateTime.now());
        draft.setReviewedAt(LocalDateTime.now());
        draft.setFinalCompanyId(company.getCompanyId());
        draft.setFinalUserId(user.getUserId());
        return registrationDraftRepository.save(draft);
    }
}
