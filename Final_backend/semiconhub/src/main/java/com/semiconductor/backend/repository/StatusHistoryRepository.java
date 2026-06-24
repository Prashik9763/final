package com.semiconductor.backend.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.StatusHistory;

public interface StatusHistoryRepository
        extends JpaRepository<StatusHistory, UUID> {

    List<StatusHistory> findByEntityTypeAndEntityIdOrderByUpdatedAtDesc(String entityType, UUID entityId);
}