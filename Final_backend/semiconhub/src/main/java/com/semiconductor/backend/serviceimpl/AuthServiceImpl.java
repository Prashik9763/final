
package com.semiconductor.backend.serviceimpl;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.InvalidCredentialsException;
import com.semiconductor.backend.config.JwtService;
import com.semiconductor.backend.dto.request.ForgotPasswordRequestDto;
import com.semiconductor.backend.dto.request.LoginRequestDto;
import com.semiconductor.backend.dto.request.RefreshTokenRequestDto;
import com.semiconductor.backend.dto.request.RegisterRequestDto;
import com.semiconductor.backend.dto.request.ResetPasswordRequestDto;
import com.semiconductor.backend.dto.request.SendRegistrationEmailOtpRequestDto;
import com.semiconductor.backend.dto.request.VerifyRegistrationEmailOtpRequestDto;
import com.semiconductor.backend.dto.response.LoginResponseDto;
import com.semiconductor.backend.dto.response.RefreshTokenResponseDto;
import com.semiconductor.backend.dto.response.RegistrationEmailOtpStatusResponseDto;
import com.semiconductor.backend.dto.response.RegisterResponseDto;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Document;
import com.semiconductor.backend.entity.RegistrationDraft;
import com.semiconductor.backend.entity.RefreshToken;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.CompanyStatus;
import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.enums.RegistrationDraftStatus;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.enums.UserStatus;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.DocumentRepository;
import com.semiconductor.backend.repository.RefreshTokenRepository;
import com.semiconductor.backend.repository.RegistrationDraftRepository;
import com.semiconductor.backend.repository.RoleRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.AuthService;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
    private static final int REGISTRATION_EMAIL_OTP_TTL_MINUTES = 10;

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final DocumentRepository documentRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RegistrationDraftRepository registrationDraftRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            DocumentRepository documentRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            RegistrationDraftRepository registrationDraftRepository,
            JwtService jwtService,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.documentRepository = documentRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.registrationDraftRepository = registrationDraftRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public LoginResponseDto login(LoginRequestDto request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        if (user.getStatus() == UserStatus.PENDING_REVIEW) {
            throw new BadRequestException("Registration is pending review");
        }

        if (user.getStatus() != UserStatus.ACTIVE
                || (user.getCompany() != null
                        && user.getCompany().getStatus() != CompanyStatus.ACTIVE)) {
            throw new BadRequestException("Account is not active");
        }

        String effectiveRole = resolveEffectiveRole(user);
        String accessToken = jwtService.generateToken(user.getEmail(), effectiveRole);
        String refreshTokenString = jwtService.generateRefreshToken(user.getEmail(), effectiveRole);

        // Save refresh token to DB
        refreshTokenRepository.deleteByUser(user);
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(refreshTokenString);
        // Default refresh expiration is 7 days (604800000 ms)
        refreshToken.setExpiryDate(Instant.now().plusMillis(604800000));
        refreshTokenRepository.save(refreshToken);

        LoginResponseDto response = new LoginResponseDto();
        response.setEmail(user.getEmail());
        response.setRole(user.getRole().getRoleName());
        response.setToken(accessToken);
        response.setRefreshToken(refreshTokenString);

        return response;
    }

    @Override
    public RegisterResponseDto register(RegisterRequestDto request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }

        if (companyRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Business email is already registered");
        }

        if (companyRepository.existsByGstNumber(request.getGstNumber())) {
            throw new BadRequestException("GST / registration number is already registered");
        }

        if (companyRepository.existsByContactNumber(request.getPhoneNumber())) {
            throw new BadRequestException("Mobile number is already registered");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Passwords do not match");
        }

        RegistrationDraft registrationDraft = registrationDraftRepository.findById(request.getRegistrationDraftId())
                .orElseThrow(() -> new BadRequestException("Registration draft not found"));

        if (!documentRepository.existsByEntityTypeAndEntityId("REGISTRATION_DRAFT", registrationDraft.getRegistrationDraftId())) {
            throw new BadRequestException("Business verification document is required");
        }

        if (registrationDraft.getEmailVerifiedAt() == null) {
            throw new BadRequestException("Email verification is required before submitting registration");
        }

        if (registrationDraft.getCompanyEmail() == null
                || !registrationDraft.getCompanyEmail().equalsIgnoreCase(request.getEmail())) {
            throw new BadRequestException("Verified email does not match the submitted registration email");
        }

        // 1. Create and Save Company
        Company company = new Company();
        company.setCompanyName(request.getCompanyName());
        company.setCompanyType(request.getCompanyType());
        company.setEmail(request.getEmail());
        company.setWebsite(request.getCompanyWebsite());
        company.setCountry(request.getCompanyCountry());
        company.setGstNumber(request.getGstNumber());
        company.setContactNumber(request.getPhoneNumber());
        company.setStatus(CompanyStatus.PENDING_REVIEW);
        company = companyRepository.save(company);

        Role role = resolveRegistrationRole(request.getCompanyType());

        // 3. Create and Save User
        User user = new User();
        user.setFullName(request.getFullName());
        user.setJobTitle(request.getAdminRole());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setStatus(UserStatus.PENDING_REVIEW);
        user.setCompany(company);
        user.setRole(role);
        user = userRepository.save(user);

        registrationDraft.setCompanyName(request.getCompanyName());
        registrationDraft.setCompanyType(request.getCompanyType());
        registrationDraft.setCompanyEmail(request.getEmail());
        registrationDraft.setCompanyWebsite(request.getCompanyWebsite());
        registrationDraft.setCompanyCountry(request.getCompanyCountry());
        registrationDraft.setGstNumber(request.getGstNumber());
        registrationDraft.setAdminFullName(request.getFullName());
        registrationDraft.setAdminRole(request.getAdminRole());
        registrationDraft.setPhoneNumber(request.getPhoneNumber());
        registrationDraft.setTermsAccepted(request.isTermsAccepted());
        registrationDraft.setStatus(RegistrationDraftStatus.PENDING_REVIEW);
        registrationDraft.setSubmittedAt(LocalDateTime.now());
        registrationDraft.setFinalCompanyId(company.getCompanyId());
        registrationDraft.setFinalUserId(user.getUserId());
        registrationDraftRepository.save(registrationDraft);

        java.util.List<Document> draftDocuments = documentRepository.findByEntityTypeAndEntityId(
                "REGISTRATION_DRAFT",
                registrationDraft.getRegistrationDraftId());
        for (Document document : draftDocuments) {
            document.setEntityType("COMPANY");
            document.setEntityId(company.getCompanyId());
            document.setUploadedBy(user);
        }
        documentRepository.saveAll(draftDocuments);

        return new RegisterResponseDto(
                user.getUserId(),
                company.getCompanyId(),
                registrationDraft.getRegistrationDraftId(),
                user.getEmail(),
                "PENDING_REVIEW",
                "Registration submitted successfully and is pending review"
        );
    }

    @Override
    public RegistrationEmailOtpStatusResponseDto sendRegistrationEmailOtp(SendRegistrationEmailOtpRequestDto request) {
        RegistrationDraft registrationDraft = registrationDraftRepository.findById(request.getRegistrationDraftId())
                .orElseThrow(() -> new BadRequestException("Registration draft not found"));

        if (!documentRepository.existsByEntityTypeAndEntityId("REGISTRATION_DRAFT", registrationDraft.getRegistrationDraftId())) {
            throw new BadRequestException("Business verification document is required before email verification");
        }

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String otp = String.format("%06d", ThreadLocalRandom.current().nextInt(0, 1_000_000));
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(REGISTRATION_EMAIL_OTP_TTL_MINUTES);

        registrationDraft.setCompanyEmail(normalizedEmail);
        registrationDraft.setEmailOtpCode(otp);
        registrationDraft.setEmailOtpExpiresAt(expiresAt);
        registrationDraft.setEmailVerifiedAt(null);
        registrationDraftRepository.save(registrationDraft);

        log.info("--------------------------------------------------------------------------------");
        log.info("REGISTRATION EMAIL OTP GENERATED FOR DRAFT: {}", registrationDraft.getRegistrationDraftId());
        log.info("Registration Email: {}", normalizedEmail);
        log.info("Registration Email OTP: {}", otp);
        log.info("OTP Expires At: {}", expiresAt);
        log.info("--------------------------------------------------------------------------------");

        return new RegistrationEmailOtpStatusResponseDto(
                registrationDraft.getRegistrationDraftId(),
                normalizedEmail,
                true,
                false,
                expiresAt,
                null,
                "Email OTP generated and printed to server logs");
    }

    @Override
    public RegistrationEmailOtpStatusResponseDto verifyRegistrationEmailOtp(VerifyRegistrationEmailOtpRequestDto request) {
        RegistrationDraft registrationDraft = registrationDraftRepository.findById(request.getRegistrationDraftId())
                .orElseThrow(() -> new BadRequestException("Registration draft not found"));

        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (registrationDraft.getCompanyEmail() == null
                || !registrationDraft.getCompanyEmail().equalsIgnoreCase(normalizedEmail)) {
            throw new BadRequestException("Email does not match the registration draft");
        }

        if (registrationDraft.getEmailOtpCode() == null || registrationDraft.getEmailOtpExpiresAt() == null) {
            throw new BadRequestException("Generate an email OTP before verification");
        }

        if (registrationDraft.getEmailOtpExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Email OTP has expired");
        }

        if (!registrationDraft.getEmailOtpCode().equals(request.getOtp().trim())) {
            throw new BadRequestException("Invalid email OTP");
        }

        LocalDateTime verifiedAt = LocalDateTime.now();
        registrationDraft.setEmailVerifiedAt(verifiedAt);
        registrationDraft.setEmailOtpCode(null);
        registrationDraft.setEmailOtpExpiresAt(null);
        registrationDraftRepository.save(registrationDraft);

        return new RegistrationEmailOtpStatusResponseDto(
                registrationDraft.getRegistrationDraftId(),
                normalizedEmail,
                true,
                true,
                null,
                verifiedAt,
                "Email verified successfully");
    }

    @Override
    public RefreshTokenResponseDto refreshToken(RefreshTokenRequestDto request) {
        String tokenStr = request.getRefreshToken();
        RefreshToken refreshToken = refreshTokenRepository.findByToken(tokenStr)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid refresh token"));

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new InvalidCredentialsException("Refresh token has expired. Please log in again.");
        }

        User user = refreshToken.getUser();
        String effectiveRole = resolveEffectiveRole(user);
        String newAccessToken = jwtService.generateToken(user.getEmail(), effectiveRole);
        String newRefreshTokenStr = jwtService.generateRefreshToken(user.getEmail(), effectiveRole);

        // Rotate Refresh Token
        refreshToken.setToken(newRefreshTokenStr);
        refreshToken.setExpiryDate(Instant.now().plusMillis(604800000));
        refreshTokenRepository.save(refreshToken);

        return new RefreshTokenResponseDto(newAccessToken, newRefreshTokenStr);
    }

    @Override
    public void forgotPassword(ForgotPasswordRequestDto request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Email not found"));

        // Generate a 15-minute token for password reset
        String resetToken = jwtService.generateToken(user.getEmail(), "RESET_PASSWORD");
        log.info("--------------------------------------------------------------------------------");
        log.info("PASSWORD RESET REQUEST INITIATED FOR: {}", user.getEmail());
        log.info("Reset Token: {}", resetToken);
        log.info("Reset Link: http://localhost:4200/auth/reset-password?token={}", resetToken);
        log.info("--------------------------------------------------------------------------------");
    }

    @Override
    public void resetPassword(ResetPasswordRequestDto request) {
        String token = request.getToken();
        if (jwtService.isTokenExpired(token)) {
            throw new BadRequestException("Reset link has expired");
        }

        String role = jwtService.extractRole(token);
        if (!"RESET_PASSWORD".equals(role)) {
            throw new BadRequestException("Invalid reset token");
        }

        String email = jwtService.extractUsername(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("PASSWORD RESET COMPLETED SUCCESSFULLY FOR: {}", email);
    }

    @Override
    public void logout(String tokenHeader) {
        jwtService.blacklistToken(tokenHeader);
        log.info("Token blacklisted successfully on logout");
    }

    private Role resolveRegistrationRole(CompanyType companyType) {
        String roleName = switch (companyType) {
            case BUYER -> "BUYER";
            case MANUFACTURER -> "MANUFACTURER";
            case DISTRIBUTOR -> "DISTRIBUTOR";
            case DESIGN -> "DESIGN_HOUSE";
        };

        return roleRepository.findByRoleName(roleName)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setRoleName(roleName);
                    role.setStatus(Status.ACTIVE);
                    role.setRoleDescription(roleName + " access");
                    return roleRepository.save(role);
                });
    }

    private String resolveEffectiveRole(User user) {
        String assignedRole = user.getRole() != null ? user.getRole().getRoleName() : null;

        if (assignedRole == null) {
            return resolveRoleFromCompanyType(user.getCompany());
        }

        if ("MANUFACTURER".equalsIgnoreCase(assignedRole) && user.getDepartment() != null) {
            return resolveManufacturerRoleFromDepartment(user.getDepartment());
        }

        if (!"ADMIN".equalsIgnoreCase(assignedRole)) {
            return assignedRole;
        }

        if (registrationDraftRepository.existsByFinalUserId(user.getUserId())) {
            return resolveRoleFromCompanyType(user.getCompany());
        }

        return assignedRole;
    }

    private String resolveRoleFromCompanyType(Company company) {
        CompanyType companyType = company != null ? company.getCompanyType() : null;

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

    private String resolveManufacturerRoleFromDepartment(Department department) {
        String departmentName = department.getDepartmentName() == null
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
}
