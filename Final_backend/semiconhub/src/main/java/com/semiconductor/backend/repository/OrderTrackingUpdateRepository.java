package com.semiconductor.backend.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.semiconductor.backend.entity.OrderTrackingUpdate;

public interface OrderTrackingUpdateRepository extends JpaRepository<OrderTrackingUpdate, UUID> {

    List<OrderTrackingUpdate> findByOrder_OrderIdOrderByUpdatedAtDesc(UUID orderId);
}
