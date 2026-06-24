package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import com.semiconductor.backend.dto.request.CreateShipmentTrackingRequestDto;
import com.semiconductor.backend.dto.request.UpdateShipmentTrackingRequestDto;
import com.semiconductor.backend.dto.response.ShipmentTrackingResponseDto;

public interface ShipmentTrackingService {

    ShipmentTrackingResponseDto createShipmentTracking(
            CreateShipmentTrackingRequestDto request);

    ShipmentTrackingResponseDto getShipmentTrackingById(
            UUID trackingId);

    List<ShipmentTrackingResponseDto>
            getAllShipmentTrackings();

    ShipmentTrackingResponseDto updateShipmentTracking(
            UUID trackingId,
            UpdateShipmentTrackingRequestDto request);

    void deleteShipmentTracking(
            UUID trackingId);
    
    List<ShipmentTrackingResponseDto>
    getTrackingByShipment(
            UUID shipmentId);

ShipmentTrackingResponseDto
    markDelivered(
            UUID trackingId);


}


