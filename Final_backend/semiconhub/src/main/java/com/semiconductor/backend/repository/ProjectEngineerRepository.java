package com.semiconductor.backend.repository;

import java.util.UUID;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.ProjectEngineer;

public interface ProjectEngineerRepository
        extends JpaRepository<ProjectEngineer, UUID> {
	List<ProjectEngineer> findByProjectProjectId(
	        UUID projectId);

	List<ProjectEngineer> findByEngineer_UserId(
	        UUID userId);
}


