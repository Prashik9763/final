package com.semiconductor.backend.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateProductionEventRequestDto;
import com.semiconductor.backend.dto.request.UpdateProductionEventRequestDto;
import com.semiconductor.backend.dto.response.ProductionEventResponseDto;
import com.semiconductor.backend.service.ProductionEventService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/production-events")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Production Event APIs")
public class ProductionEventController {

    private final ProductionEventService productionEventService;

    public ProductionEventController(
            ProductionEventService productionEventService) {

        this.productionEventService = productionEventService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<ProductionEventResponseDto>>
            createEvent(
                    @Valid
                    @RequestBody
                    CreateProductionEventRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Event created successfully",
                        productionEventService.createEvent(
                                request)));
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<ApiResponse<ProductionEventResponseDto>>
            getEventById(
                    @PathVariable UUID eventId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Event fetched successfully",
                        productionEventService.getEventById(
                                eventId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductionEventResponseDto>>>
            getAllEvents() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Events fetched successfully",
                        productionEventService.getAllEvents()));
    }

    @PutMapping("/{eventId}")
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<ProductionEventResponseDto>>
            updateEvent(
                    @PathVariable UUID eventId,
                    @Valid
                    @RequestBody
                    UpdateProductionEventRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Event updated successfully",
                        productionEventService.updateEvent(
                                eventId,
                                request)));
    }

    @DeleteMapping("/{eventId}")
    @PreAuthorize("hasRole('MANUFACTURER')")
    public ResponseEntity<ApiResponse<String>>
            deleteEvent(
                    @PathVariable UUID eventId) {

        productionEventService.deleteEvent(eventId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Event deleted successfully",
                        "SUCCESS"));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<ProductionEventResponseDto>>>
            getEventsPaged(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size,
                    @RequestParam(defaultValue = "eventId") String sortBy,
                    @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Events fetched successfully",
                        productionEventService.getEvents(
                                page,
                                size,
                                sortBy,
                                direction)));
    }

    @GetMapping("/batch/{batchId}")
    public ResponseEntity<ApiResponse<Page<ProductionEventResponseDto>>>
            getEventsByBatch(
                    @PathVariable UUID batchId,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Events fetched successfully",
                        productionEventService.getEventsByBatch(
                                batchId,
                                page,
                                size)));
    }
}



