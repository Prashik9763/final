package com.semiconductor.backend.service;

import com.semiconductor.backend.dto.request.LoginRequestDto;
import com.semiconductor.backend.dto.request.RegisterRequestDto;
import com.semiconductor.backend.dto.request.RefreshTokenRequestDto;
import com.semiconductor.backend.dto.request.ForgotPasswordRequestDto;
import com.semiconductor.backend.dto.request.ResetPasswordRequestDto;
import com.semiconductor.backend.dto.request.SendRegistrationEmailOtpRequestDto;
import com.semiconductor.backend.dto.request.VerifyRegistrationEmailOtpRequestDto;
import com.semiconductor.backend.dto.response.LoginResponseDto;
import com.semiconductor.backend.dto.response.RegistrationEmailOtpStatusResponseDto;
import com.semiconductor.backend.dto.response.RegisterResponseDto;
import com.semiconductor.backend.dto.response.RefreshTokenResponseDto;

public interface AuthService {

    LoginResponseDto login(LoginRequestDto request);

    RegisterResponseDto register(RegisterRequestDto request);

    RegistrationEmailOtpStatusResponseDto sendRegistrationEmailOtp(SendRegistrationEmailOtpRequestDto request);

    RegistrationEmailOtpStatusResponseDto verifyRegistrationEmailOtp(VerifyRegistrationEmailOtpRequestDto request);

    RefreshTokenResponseDto refreshToken(RefreshTokenRequestDto request);

    void forgotPassword(ForgotPasswordRequestDto request);

    void resetPassword(ResetPasswordRequestDto request);

    void logout(String tokenHeader);
}
