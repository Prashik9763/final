package com.semiconductor.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.LoginRequestDto;
import com.semiconductor.backend.dto.request.RegisterRequestDto;
import com.semiconductor.backend.dto.request.RefreshTokenRequestDto;
import com.semiconductor.backend.dto.request.ForgotPasswordRequestDto;
import com.semiconductor.backend.dto.request.ResetPasswordRequestDto;
import com.semiconductor.backend.dto.request.SendRegistrationEmailOtpRequestDto;
import com.semiconductor.backend.dto.request.VerifyRegistrationEmailOtpRequestDto;
import com.semiconductor.backend.dto.response.AuthPlatformMetricsResponseDto;
import com.semiconductor.backend.dto.response.LoginResponseDto;
import com.semiconductor.backend.dto.response.RegistrationEmailOtpStatusResponseDto;
import com.semiconductor.backend.dto.response.RegisterResponseDto;
import com.semiconductor.backend.dto.response.RefreshTokenResponseDto;
import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.RfqRepository;
import com.semiconductor.backend.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final RfqRepository rfqRepository;
    private final CompanyRepository companyRepository;

    public AuthController(
            AuthService authService,
            RfqRepository rfqRepository,
            CompanyRepository companyRepository) {

        this.authService = authService;
        this.rfqRepository = rfqRepository;
        this.companyRepository = companyRepository;
    }

    @GetMapping("/platform-metrics")
    public ResponseEntity<ApiResponse<AuthPlatformMetricsResponseDto>> platformMetrics() {

        AuthPlatformMetricsResponseDto metrics =
                new AuthPlatformMetricsResponseDto(
                        rfqRepository.count(),
                        companyRepository.countByCompanyType(
                                CompanyType.MANUFACTURER),
                        companyRepository.countByCompanyType(
                                CompanyType.DESIGN));

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Platform metrics loaded successfully",
                        metrics));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDto>> login(
            @Valid @RequestBody LoginRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Login successful",
                        authService.login(request)));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponseDto>> register(
            @Valid @RequestBody RegisterRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Registration successful",
                        authService.register(request)));
    }

    @PostMapping("/register/email-otp/send")
    public ResponseEntity<ApiResponse<RegistrationEmailOtpStatusResponseDto>> sendRegistrationEmailOtp(
            @Valid @RequestBody SendRegistrationEmailOtpRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Registration email OTP generated successfully",
                        authService.sendRegistrationEmailOtp(request)));
    }

    @PostMapping("/register/email-otp/verify")
    public ResponseEntity<ApiResponse<RegistrationEmailOtpStatusResponseDto>> verifyRegistrationEmailOtp(
            @Valid @RequestBody VerifyRegistrationEmailOtpRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Registration email OTP verified successfully",
                        authService.verifyRegistrationEmailOtp(request)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<RefreshTokenResponseDto>> refresh(
            @Valid @RequestBody RefreshTokenRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Token refreshed successfully",
                        authService.refreshToken(request)));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequestDto request) {

        authService.forgotPassword(request);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Password reset email link generated and printed to server logs",
                        null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequestDto request) {

        authService.resetPassword(request);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Password reset successfully",
                        null));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader("Authorization") String authHeader) {

        authService.logout(authHeader);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Logout successful",
                        null));
    }
}
