package com.semiconductor.backend.repository;

import java.util.UUID;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.ShipmentTracking;

public interface ShipmentTrackingRepository
        extends JpaRepository<ShipmentTracking, UUID> {
	
	

	List<ShipmentTracking> findByShipment_ShipmentId(
	        UUID shipmentId);
	
	boolean existsByShipment_ShipmentId(
	        UUID shipmentId);


}