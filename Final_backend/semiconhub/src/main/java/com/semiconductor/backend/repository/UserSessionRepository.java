package com.semiconductor.backend.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.UserSession;

public interface UserSessionRepository
        extends JpaRepository<UserSession, UUID> {

}
