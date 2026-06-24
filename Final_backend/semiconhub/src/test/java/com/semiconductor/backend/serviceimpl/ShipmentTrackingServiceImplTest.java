package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateShipmentTrackingRequestDto;
import com.semiconductor.backend.dto.request.UpdateShipmentTrackingRequestDto;
import com.semiconductor.backend.dto.response.ShipmentTrackingResponseDto;
import com.semiconductor.backend.entity.Shipment;
import com.semiconductor.backend.entity.ShipmentTracking;
import com.semiconductor.backend.repository.ShipmentRepository;
import com.semiconductor.backend.repository.ShipmentTrackingRepository;
import com.semiconductor.backend.serviceimpl.ShipmentTrackingServiceImpl;

@ExtendWith(MockitoExtension.class)
class ShipmentTrackingServiceImplTest {

    @Mock
    private ShipmentTrackingRepository repository;

    @Mock
    private ShipmentRepository shipmentRepository;

    @InjectMocks
    private ShipmentTrackingServiceImpl service;

    @Test
    void createShipmentTracking_ShouldReturnResponse() {

        UUID shipmentId = UUID.randomUUID();

        CreateShipmentTrackingRequestDto request =
                new CreateShipmentTrackingRequestDto();

        request.setShipmentId(shipmentId);
        request.setLocation("Mumbai");
        request.setTrackingStatus("IN_TRANSIT");

        Shipment shipment = new Shipment();
        shipment.setShipmentId(shipmentId);
        shipment.setTrackingNumber("TRK001");

        ShipmentTracking tracking =
                new ShipmentTracking();

        tracking.setTrackingId(
                UUID.randomUUID());

        tracking.setShipment(shipment);
        tracking.setLocation("Mumbai");
        tracking.setTrackingStatus("IN_TRANSIT");

        when(shipmentRepository.findById(
                shipmentId))
                .thenReturn(Optional.of(shipment));

        when(repository.save(
                any(ShipmentTracking.class)))
                .thenReturn(tracking);

        ShipmentTrackingResponseDto response =
                service.createShipmentTracking(request);

        assertNotNull(response);

        assertEquals(
                "Mumbai",
                response.getLocation());
    }

    @Test
    void createShipmentTracking_WhenShipmentNotFound_ShouldThrowException() {

        UUID shipmentId = UUID.randomUUID();

        CreateShipmentTrackingRequestDto request =
                new CreateShipmentTrackingRequestDto();

        request.setShipmentId(shipmentId);

        when(shipmentRepository.findById(
                shipmentId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createShipmentTracking(request));
    }

    @Test
    void getShipmentTrackingById_ShouldReturnResponse() {

        UUID trackingId = UUID.randomUUID();

        Shipment shipment = new Shipment();
        shipment.setShipmentId(UUID.randomUUID());
        shipment.setTrackingNumber("TRK001");

        ShipmentTracking tracking =
                new ShipmentTracking();

        tracking.setTrackingId(trackingId);
        tracking.setShipment(shipment);

        when(repository.findById(trackingId))
                .thenReturn(Optional.of(tracking));

        ShipmentTrackingResponseDto response =
                service.getShipmentTrackingById(
                        trackingId);

        assertEquals(
                trackingId,
                response.getTrackingId());
    }

    @Test
    void getShipmentTrackingById_WhenNotFound_ShouldThrowException() {

        UUID trackingId = UUID.randomUUID();

        when(repository.findById(trackingId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getShipmentTrackingById(
                        trackingId));
    }

    @Test
    void updateShipmentTracking_ShouldUpdateFields() {

        UUID trackingId = UUID.randomUUID();

        Shipment shipment = new Shipment();
        shipment.setShipmentId(UUID.randomUUID());
        shipment.setTrackingNumber("TRK001");

        ShipmentTracking tracking =
                new ShipmentTracking();

        tracking.setTrackingId(trackingId);
        tracking.setShipment(shipment);

        UpdateShipmentTrackingRequestDto request =
                new UpdateShipmentTrackingRequestDto();

        request.setLocation("Delhi");

        when(repository.findById(trackingId))
                .thenReturn(Optional.of(tracking));

        when(repository.save(
                any(ShipmentTracking.class)))
                .thenReturn(tracking);

        ShipmentTrackingResponseDto response =
                service.updateShipmentTracking(
                        trackingId,
                        request);

        assertEquals(
                "Delhi",
                response.getLocation());
    }

    @Test
    void deleteShipmentTracking_ShouldCallRepository() {

        UUID trackingId = UUID.randomUUID();

        when(repository.existsById(trackingId))
                .thenReturn(true);

        service.deleteShipmentTracking(trackingId);

        verify(repository)
                .deleteById(trackingId);
    }

    @Test
    void getAllShipmentTrackings_ShouldReturnList() {

        Shipment shipment = new Shipment();
        shipment.setShipmentId(UUID.randomUUID());
        shipment.setTrackingNumber("TRK001");

        ShipmentTracking tracking =
                new ShipmentTracking();

        tracking.setTrackingId(UUID.randomUUID());
        tracking.setShipment(shipment);

        when(repository.findAll())
                .thenReturn(
                        java.util.List.of(tracking));

        assertEquals(
                1,
                service.getAllShipmentTrackings().size());
    }
}