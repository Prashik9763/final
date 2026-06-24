package com.semiconductor.backend.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.Document;

public interface DocumentRepository
        extends JpaRepository<Document, UUID> {

    List<Document> findByEntityTypeAndEntityId(String entityType, UUID entityId);

    boolean existsByEntityTypeAndEntityId(String entityType, UUID entityId);
}
