package com.semiconductor.backend.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.entity.RfqItem;

public interface RfqItemRepository
        extends JpaRepository<RfqItem, UUID> {
	
	boolean existsByRfqAndChip(
	        Rfq rfq,
	        Chip chip);

    List<RfqItem> findByRfqRfqId(UUID rfqId);
}