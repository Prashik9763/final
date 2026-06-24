package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateShipmentTrackingRequestDto;
import com.semiconductor.backend.dto.request.UpdateShipmentTrackingRequestDto;
import com.semiconductor.backend.dto.response.ShipmentTrackingResponseDto;
import com.semiconductor.backend.entity.Shipment;
import com.semiconductor.backend.entity.ShipmentTracking;
import com.semiconductor.backend.repository.ShipmentRepository;
import com.semiconductor.backend.repository.ShipmentTrackingRepository;
import com.semiconductor.backend.service.ShipmentTrackingService;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ShipmentTrackingServiceImpl
        implements ShipmentTrackingService {

    private final ShipmentTrackingRepository repository;

    private final ShipmentRepository shipmentRepository;

    public ShipmentTrackingServiceImpl(
            ShipmentTrackingRepository repository,
            ShipmentRepository shipmentRepository) {

        this.repository = repository;
        this.shipmentRepository = shipmentRepository;
    }

    @Override
    public ShipmentTrackingResponseDto createShipmentTracking(
            CreateShipmentTrackingRequestDto request) {

        Shipment shipment =
                shipmentRepository.findById(
                        request.getShipmentId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Shipment not found"));
        
        if (repository.existsByShipment_ShipmentId(
                request.getShipmentId())) {

            throw new BadRequestException(
                    "Tracking record already exists");
        }

        ShipmentTracking tracking =
                new ShipmentTracking();

        tracking.setShipment(shipment);
        tracking.setLocation(request.getLocation());
        tracking.setTrackingStatus(
                request.getTrackingStatus());

        return mapToResponse(
                repository.save(tracking));
    }

    @Override
    public ShipmentTrackingResponseDto getShipmentTrackingById(
            UUID trackingId) {

        ShipmentTracking tracking =
                repository.findById(trackingId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Tracking record not found"));

        return mapToResponse(tracking);
    }

    @Override
    public List<ShipmentTrackingResponseDto>
            getAllShipmentTrackings() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ShipmentTrackingResponseDto updateShipmentTracking(
            UUID trackingId,
            UpdateShipmentTrackingRequestDto request) {

        ShipmentTracking tracking =
                repository.findById(trackingId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Tracking record not found"));

        if (request.getLocation() != null) {
            tracking.setLocation(
                    request.getLocation());
        }

        if (request.getTrackingStatus() != null) {
            tracking.setTrackingStatus(
                    request.getTrackingStatus());
        }

        return mapToResponse(
                repository.save(tracking));
    }

    @Override
    public void deleteShipmentTracking(
            UUID trackingId) {

        if (!repository.existsById(
                trackingId)) {

            throw new ResourceNotFoundException(
                    "Tracking record not found");
        }

        repository.deleteById(
                trackingId);
    }

    private ShipmentTrackingResponseDto mapToResponse(
            ShipmentTracking tracking) {

        ShipmentTrackingResponseDto dto =
                new ShipmentTrackingResponseDto();

        dto.setTrackingId(
                tracking.getTrackingId());

        dto.setShipmentId(
                tracking.getShipment()
                        .getShipmentId());

        dto.setTrackingNumber(
                tracking.getShipment()
                        .getTrackingNumber());

        dto.setLocation(
                tracking.getLocation());

        dto.setTrackingStatus(
                tracking.getTrackingStatus());

        return dto;
    }
    
    @Override
    public List<ShipmentTrackingResponseDto>
            getTrackingByShipment(
                    UUID shipmentId) {

        return repository
                .findByShipment_ShipmentId(
                        shipmentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ShipmentTrackingResponseDto
            markDelivered(
                    UUID trackingId) {

        ShipmentTracking tracking =
                repository.findById(
                        trackingId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Tracking record not found"));

        if ("DELIVERED".equalsIgnoreCase(
                tracking.getTrackingStatus())) {

            throw new BadRequestException(
                    "Shipment already delivered");
        }

        tracking.setTrackingStatus(
                "DELIVERED");

        return mapToResponse(
                repository.save(
                        tracking));
    }

}
