package com.semiconductor.backend.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderResponseDto {

    private UUID orderId;

    private String orderNumber;

    private UUID buyerCompanyId;

    private String buyerCompanyName;

    private UUID distributorCompanyId;

    private String distributorCompanyName;

    private UUID inventoryId;

    private UUID chipId;

    private String chipName;

    private String chipType;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal totalAmount;

    private String currentStatus;

    private String trackingNumber;

    private String logisticsPartner;

    private String trackingUrl;

    private String shippingNotes;

    private String shippingAddress;

    private String latestTrackingStatus;

    private String latestTrackingLocation;

    private String latestTrackingNotes;

    private LocalDateTime latestTrackingAt;

    private LocalDateTime orderDate;

    private LocalDateTime lastUpdatedAt;

    private LocalDateTime deliveredAt;
}
