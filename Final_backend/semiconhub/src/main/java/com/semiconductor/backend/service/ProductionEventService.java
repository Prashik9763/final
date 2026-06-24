package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateProductionEventRequestDto;
import com.semiconductor.backend.dto.request.UpdateProductionEventRequestDto;
import com.semiconductor.backend.dto.response.ProductionEventResponseDto;

public interface ProductionEventService {

    ProductionEventResponseDto createEvent(
            CreateProductionEventRequestDto request);

    ProductionEventResponseDto getEventById(
            UUID eventId);

    List<ProductionEventResponseDto> getAllEvents();

    ProductionEventResponseDto updateEvent(
            UUID eventId,
            UpdateProductionEventRequestDto request);

    void deleteEvent(
            UUID eventId);

    Page<ProductionEventResponseDto> getEvents(
            int page,
            int size,
            String sortBy,
            String direction);

    Page<ProductionEventResponseDto> getEventsByBatch(
            UUID batchId,
            int page,
            int size);
}

