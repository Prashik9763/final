package com.semiconductor.backend.repository;


import java.util.*;


import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.CollaborationHub;

public interface CollaborationHubRepository
        extends JpaRepository<CollaborationHub, UUID> {
	
	List<CollaborationHub> findByProject_ProjectId(
	        UUID projectId);
	
    List<CollaborationHub> findByManufacturerCompany_CompanyId(
	        UUID companyId);

    List<CollaborationHub> findByProject_ProjectIdIn(
            Collection<UUID> projectIds);

}

