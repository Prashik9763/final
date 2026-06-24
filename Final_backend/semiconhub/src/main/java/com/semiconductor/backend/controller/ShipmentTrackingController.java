package com.semiconductor.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateShipmentTrackingRequestDto;
import com.semiconductor.backend.dto.request.UpdateShipmentTrackingRequestDto;
import com.semiconductor.backend.dto.response.ShipmentTrackingResponseDto;
import com.semiconductor.backend.service.ShipmentTrackingService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/shipment-tracking")
@SecurityRequirement(name = "bearerAuth")
public class ShipmentTrackingController {

    private final ShipmentTrackingService service;

    public ShipmentTrackingController(
            ShipmentTrackingService service) {

        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ShipmentTrackingResponseDto>>
            createShipmentTracking(
                    @Valid
                    @RequestBody
                    CreateShipmentTrackingRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Tracking record created successfully",
                        service.createShipmentTracking(
                                request)));
    }

    @GetMapping("/{trackingId}")
    public ResponseEntity<ApiResponse<ShipmentTrackingResponseDto>>
            getShipmentTrackingById(
                    @PathVariable UUID trackingId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Tracking record fetched successfully",
                        service.getShipmentTrackingById(
                                trackingId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ShipmentTrackingResponseDto>>>
            getAllShipmentTrackings() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Tracking records fetched successfully",
                        service.getAllShipmentTrackings()));
    }

    @PutMapping("/{trackingId}")
    public ResponseEntity<ApiResponse<ShipmentTrackingResponseDto>>
            updateShipmentTracking(
                    @PathVariable UUID trackingId,
                    @Valid
                    @RequestBody
                    UpdateShipmentTrackingRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Tracking record updated successfully",
                        service.updateShipmentTracking(
                                trackingId,
                                request)));
    }

    @DeleteMapping("/{trackingId}")
    public ResponseEntity<ApiResponse<String>>
            deleteShipmentTracking(
                    @PathVariable UUID trackingId) {

        service.deleteShipmentTracking(
                trackingId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Tracking record deleted successfully",
                        "SUCCESS"));
    }
    
    @GetMapping("/shipment/{shipmentId}")
    public ResponseEntity<ApiResponse<List<ShipmentTrackingResponseDto>>>
            getTrackingByShipment(
                    @PathVariable UUID shipmentId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Tracking records fetched successfully",
                        service.getTrackingByShipment(
                                shipmentId)));
    }

    @PutMapping("/{trackingId}/delivered")
    public ResponseEntity<ApiResponse<ShipmentTrackingResponseDto>>
            markDelivered(
                    @PathVariable UUID trackingId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Shipment marked as delivered",
                        service.markDelivered(
                                trackingId)));
    }


}