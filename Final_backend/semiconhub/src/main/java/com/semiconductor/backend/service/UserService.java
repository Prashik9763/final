
package com.semiconductor.backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.dto.request.CreateUserRequestDto;
import com.semiconductor.backend.dto.request.UpdateUserRequestDto;
import com.semiconductor.backend.dto.request.ChangePasswordRequestDto;
import com.semiconductor.backend.dto.response.UserResponseDto;

public interface UserService {

    UserResponseDto createUser(CreateUserRequestDto request);

    UserResponseDto getUserById(UUID userId);

    List<UserResponseDto> getAllUsers();

    UserResponseDto updateUser(UUID userId, UpdateUserRequestDto request);

    void deleteUser(UUID userId);

    Page<UserResponseDto> getPagedUsers(Pageable pageable, UUID companyId, String roleName);

    void changePassword(UUID userId, ChangePasswordRequestDto request);

    UserResponseDto getUserByEmail(String email);
}