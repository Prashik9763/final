package com.semiconductor.backend.dto.request;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserSessionRequestDto {

    
    private LocalDateTime logoutTime;

    private String ipAddress;
}