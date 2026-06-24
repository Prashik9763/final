package com.semiconductor.backend.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.AuditLog;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, UUID> {

}