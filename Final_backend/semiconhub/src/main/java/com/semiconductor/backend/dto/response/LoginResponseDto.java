package com.semiconductor.backend.dto.response;

import lombok.Getter;

import lombok.Setter;

@Getter
@Setter
public class LoginResponseDto {

    private String token;

    private String refreshToken;

    private String email;

    private String role;
}