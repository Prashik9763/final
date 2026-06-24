package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateShipmentRequestDto;
import com.semiconductor.backend.dto.request.UpdateShipmentRequestDto;
import com.semiconductor.backend.dto.response.ShipmentResponseDto;
import com.semiconductor.backend.service.ShipmentService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/shipments")
@SecurityRequirement(name = "bearerAuth")
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(
            ShipmentService shipmentService) {

        this.shipmentService = shipmentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ShipmentResponseDto>>
            createShipment(
                    @Valid
                    @RequestBody
                    CreateShipmentRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Shipment created successfully",
                        shipmentService.createShipment(
                                request)));
    }

    @GetMapping("/{shipmentId}")
    public ResponseEntity<ApiResponse<ShipmentResponseDto>>
            getShipmentById(
                    @PathVariable UUID shipmentId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Shipment fetched successfully",
                        shipmentService.getShipmentById(
                                shipmentId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ShipmentResponseDto>>>
            getAllShipments() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Shipments fetched successfully",
                        shipmentService.getAllShipments()));
    }

    @PutMapping("/{shipmentId}")
    public ResponseEntity<ApiResponse<ShipmentResponseDto>>
            updateShipment(
                    @PathVariable UUID shipmentId,
                    @Valid
                    @RequestBody
                    UpdateShipmentRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Shipment updated successfully",
                        shipmentService.updateShipment(
                                shipmentId,
                                request)));
    }

    @DeleteMapping("/{shipmentId}")
    public ResponseEntity<ApiResponse<String>>
            deleteShipment(
                    @PathVariable UUID shipmentId) {

        shipmentService.deleteShipment(
                shipmentId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Shipment deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<ShipmentResponseDto>>>
            getShipmentsPaged(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size,
                    @RequestParam(defaultValue = "shipmentId") String sortBy,
                    @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Shipments fetched successfully",
                        shipmentService.getShipments(
                                page,
                                size,
                                sortBy,
                                direction)));
    }
    
    @GetMapping("/tracking/{trackingNumber}")
    public ResponseEntity<ApiResponse<ShipmentResponseDto>>
            getShipmentByTrackingNumber(
                    @PathVariable String trackingNumber) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Shipment fetched successfully",
                        shipmentService
                                .getShipmentByTrackingNumber(
                                        trackingNumber)));
    }
    
    @PutMapping("/{shipmentId}/dispatch")
    public ResponseEntity<ApiResponse<ShipmentResponseDto>>
            dispatchShipment(
                    @PathVariable UUID shipmentId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Shipment dispatched successfully",
                        shipmentService.dispatchShipment(
                                shipmentId)));
    }
    
    @PutMapping("/{shipmentId}/deliver")
    public ResponseEntity<ApiResponse<ShipmentResponseDto>>
            deliverShipment(
                    @PathVariable UUID shipmentId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Shipment delivered successfully",
                        shipmentService.deliverShipment(
                                shipmentId)));
    }
}

