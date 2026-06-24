package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateShipmentRequestDto;
import com.semiconductor.backend.dto.request.UpdateShipmentRequestDto;
import com.semiconductor.backend.dto.response.ShipmentResponseDto;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.entity.Shipment;
import com.semiconductor.backend.repository.RfqRepository;
import com.semiconductor.backend.repository.ShipmentRepository;

@ExtendWith(MockitoExtension.class)
class ShipmentServiceImplTest {

    @Mock
    private ShipmentRepository shipmentRepository;

    @Mock
    private RfqRepository rfqRepository;

    @InjectMocks
    private ShipmentServiceImpl service;

    @Test
    void createShipment_ShouldReturnResponse() {

        UUID rfqId = UUID.randomUUID();

        CreateShipmentRequestDto request =
                new CreateShipmentRequestDto();

        request.setRfqId(rfqId);
        request.setTrackingNumber("TRK001");

        Rfq rfq = new Rfq();
        rfq.setRfqId(rfqId);

        Shipment shipment = new Shipment();
        shipment.setShipmentId(UUID.randomUUID());
        shipment.setRfq(rfq);
        shipment.setTrackingNumber("TRK001");

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.of(rfq));

        when(shipmentRepository.existsByTrackingNumber("TRK001"))
                .thenReturn(false);

        when(shipmentRepository.save(any(Shipment.class)))
                .thenReturn(shipment);

        ShipmentResponseDto response =
                service.createShipment(request);

        assertNotNull(response);

        assertEquals(
                "TRK001",
                response.getTrackingNumber());
    }

    @Test
    void createShipment_WhenRfqNotFound_ShouldThrowException() {

        UUID rfqId = UUID.randomUUID();

        CreateShipmentRequestDto request =
                new CreateShipmentRequestDto();

        request.setRfqId(rfqId);

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createShipment(request));
    }

    @Test
    void createShipment_WhenTrackingExists_ShouldThrowException() {

        UUID rfqId = UUID.randomUUID();

        CreateShipmentRequestDto request =
                new CreateShipmentRequestDto();

        request.setRfqId(rfqId);
        request.setTrackingNumber("TRK001");

        Rfq rfq = new Rfq();
        rfq.setRfqId(rfqId);

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.of(rfq));

        when(shipmentRepository.existsByTrackingNumber("TRK001"))
                .thenReturn(true);

        assertThrows(
                BadRequestException.class,
                () -> service.createShipment(request));
    }

    @Test
    void getShipmentById_ShouldReturnResponse() {

        UUID shipmentId = UUID.randomUUID();

        Rfq rfq = new Rfq();
        rfq.setRfqId(UUID.randomUUID());

        Shipment shipment = new Shipment();
        shipment.setShipmentId(shipmentId);
        shipment.setRfq(rfq);

        when(shipmentRepository.findById(shipmentId))
                .thenReturn(Optional.of(shipment));

        ShipmentResponseDto response =
                service.getShipmentById(shipmentId);

        assertEquals(
                shipmentId,
                response.getShipmentId());
    }

    @Test
    void getShipmentById_WhenNotFound_ShouldThrowException() {

        UUID shipmentId = UUID.randomUUID();

        when(shipmentRepository.findById(shipmentId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getShipmentById(shipmentId));
    }

    @Test
    void updateShipment_ShouldUpdateFields() {

        UUID shipmentId = UUID.randomUUID();

        Rfq rfq = new Rfq();
        rfq.setRfqId(UUID.randomUUID());

        Shipment shipment = new Shipment();
        shipment.setShipmentId(shipmentId);
        shipment.setRfq(rfq);

        UpdateShipmentRequestDto request =
                new UpdateShipmentRequestDto();

        request.setLogisticsPartner("DHL");

        when(shipmentRepository.findById(shipmentId))
                .thenReturn(Optional.of(shipment));

        when(shipmentRepository.save(any(Shipment.class)))
                .thenReturn(shipment);

        ShipmentResponseDto response =
                service.updateShipment(
                        shipmentId,
                        request);

        assertEquals(
                "DHL",
                response.getLogisticsPartner());
    }

    @Test
    void deleteShipment_ShouldCallRepository() {

        UUID shipmentId = UUID.randomUUID();

        when(shipmentRepository.existsById(shipmentId))
                .thenReturn(true);

        service.deleteShipment(shipmentId);

        verify(shipmentRepository)
                .deleteById(shipmentId);
    }

    @Test
    void deleteShipment_WhenNotFound_ShouldThrowException() {

        UUID shipmentId = UUID.randomUUID();

        when(shipmentRepository.existsById(shipmentId))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteShipment(shipmentId));
    }

    @Test
    void getAllShipments_ShouldReturnList() {

        Rfq rfq = new Rfq();
        rfq.setRfqId(UUID.randomUUID());

        Shipment shipment = new Shipment();
        shipment.setShipmentId(UUID.randomUUID());
        shipment.setRfq(rfq);

        when(shipmentRepository.findAll())
                .thenReturn(List.of(shipment));

        assertEquals(
                1,
                service.getAllShipments().size());
    }

    @Test
    void getShipmentByTrackingNumber_ShouldReturnResponse() {

        String trackingNumber = "TRK001";

        Rfq rfq = new Rfq();
        rfq.setRfqId(UUID.randomUUID());

        Shipment shipment = new Shipment();
        shipment.setShipmentId(UUID.randomUUID());
        shipment.setRfq(rfq);
        shipment.setTrackingNumber(trackingNumber);

        when(shipmentRepository.findByTrackingNumber(
                trackingNumber))
                .thenReturn(Optional.of(shipment));

        ShipmentResponseDto response =
                service.getShipmentByTrackingNumber(
                        trackingNumber);

        assertEquals(
                trackingNumber,
                response.getTrackingNumber());
    }

    @Test
    void dispatchShipment_ShouldUpdateStatus() {

        UUID shipmentId = UUID.randomUUID();

        Rfq rfq = new Rfq();
        rfq.setRfqId(UUID.randomUUID());

        Shipment shipment = new Shipment();
        shipment.setShipmentId(shipmentId);
        shipment.setRfq(rfq);

        when(shipmentRepository.findById(shipmentId))
                .thenReturn(Optional.of(shipment));

        when(shipmentRepository.save(any(Shipment.class)))
                .thenReturn(shipment);

        ShipmentResponseDto response =
                service.dispatchShipment(shipmentId);

        assertEquals(
                "IN_TRANSIT",
                response.getShipmentStatus());
    }

    @Test
    void deliverShipment_ShouldUpdateStatus() {

        UUID shipmentId = UUID.randomUUID();

        Rfq rfq = new Rfq();
        rfq.setRfqId(UUID.randomUUID());

        Shipment shipment = new Shipment();
        shipment.setShipmentId(shipmentId);
        shipment.setRfq(rfq);
        shipment.setShipmentStatus("IN_TRANSIT");

        when(shipmentRepository.findById(shipmentId))
                .thenReturn(Optional.of(shipment));

        when(shipmentRepository.save(any(Shipment.class)))
                .thenReturn(shipment);

        ShipmentResponseDto response =
                service.deliverShipment(shipmentId);

        assertEquals(
                "DELIVERED",
                response.getShipmentStatus());
    }
}