package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateShipmentRequestDto;
import com.semiconductor.backend.dto.request.UpdateShipmentRequestDto;
import com.semiconductor.backend.dto.response.ShipmentResponseDto;

public interface ShipmentService {

    ShipmentResponseDto createShipment(
            CreateShipmentRequestDto request);

    ShipmentResponseDto getShipmentById(
            UUID shipmentId);

    List<ShipmentResponseDto> getAllShipments();

    ShipmentResponseDto updateShipment(
            UUID shipmentId,
            UpdateShipmentRequestDto request);

    void deleteShipment(
            UUID shipmentId);

    Page<ShipmentResponseDto> getShipments(
            int page,
            int size,
            String sortBy,
            String direction);

	ShipmentResponseDto getShipmentByTrackingNumber(String trackingNumber);

	ShipmentResponseDto dispatchShipment(UUID shipmentId);

	ShipmentResponseDto deliverShipment(UUID shipmentId);
    
    

}

