package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateProductionEventRequestDto;
import com.semiconductor.backend.dto.request.UpdateProductionEventRequestDto;
import com.semiconductor.backend.dto.response.ProductionEventResponseDto;
import com.semiconductor.backend.entity.ProductionBatch;
import com.semiconductor.backend.entity.ProductionEvent;
import com.semiconductor.backend.repository.ProductionBatchRepository;
import com.semiconductor.backend.repository.ProductionEventRepository;

@ExtendWith(MockitoExtension.class)
class ProductionEventServiceImplTest {

    @Mock
    private ProductionEventRepository eventRepository;

    @Mock
    private ProductionBatchRepository batchRepository;

    @InjectMocks
    private ProductionEventServiceImpl service;

    @Test
    void createEvent_ShouldReturnResponse() {

        UUID batchId = UUID.randomUUID();

        CreateProductionEventRequestDto request =
                new CreateProductionEventRequestDto();

        request.setBatchId(batchId);
        request.setEventDescription(
                "Wafer fabrication completed");

        ProductionBatch batch =
                new ProductionBatch();

        batch.setBatchId(batchId);
        batch.setBatchCode("BATCH001");

        ProductionEvent event =
                new ProductionEvent();

        event.setEventId(UUID.randomUUID());
        event.setBatch(batch);
        event.setEventDescription(
                "Wafer fabrication completed");

        when(batchRepository.findById(batchId))
                .thenReturn(Optional.of(batch));

        when(eventRepository.save(any(ProductionEvent.class)))
                .thenReturn(event);

        ProductionEventResponseDto response =
                service.createEvent(request);

        assertNotNull(response);

        assertEquals(
                "Wafer fabrication completed",
                response.getEventDescription());
    }

    @Test
    void createEvent_WhenBatchNotFound_ShouldThrowException() {

        UUID batchId = UUID.randomUUID();

        CreateProductionEventRequestDto request =
                new CreateProductionEventRequestDto();

        request.setBatchId(batchId);

        when(batchRepository.findById(batchId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createEvent(request));
    }

    @Test
    void getEventById_ShouldReturnResponse() {

        UUID eventId = UUID.randomUUID();

        ProductionBatch batch =
                new ProductionBatch();

        batch.setBatchId(UUID.randomUUID());
        batch.setBatchCode("BATCH001");

        ProductionEvent event =
                new ProductionEvent();

        event.setEventId(eventId);
        event.setBatch(batch);

        when(eventRepository.findById(eventId))
                .thenReturn(Optional.of(event));

        ProductionEventResponseDto response =
                service.getEventById(eventId);

        assertEquals(
                eventId,
                response.getEventId());
    }

    @Test
    void getEventById_WhenNotFound_ShouldThrowException() {

        UUID eventId = UUID.randomUUID();

        when(eventRepository.findById(eventId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getEventById(eventId));
    }

    @Test
    void updateEvent_ShouldUpdateDescription() {

        UUID eventId = UUID.randomUUID();

        ProductionBatch batch =
                new ProductionBatch();

        batch.setBatchId(UUID.randomUUID());
        batch.setBatchCode("BATCH001");

        ProductionEvent event =
                new ProductionEvent();

        event.setEventId(eventId);
        event.setBatch(batch);

        UpdateProductionEventRequestDto request =
                new UpdateProductionEventRequestDto();

        request.setEventDescription(
                "Testing completed");

        when(eventRepository.findById(eventId))
                .thenReturn(Optional.of(event));

        when(eventRepository.save(any(ProductionEvent.class)))
                .thenReturn(event);

        ProductionEventResponseDto response =
                service.updateEvent(
                        eventId,
                        request);

        assertEquals(
                "Testing completed",
                response.getEventDescription());
    }

    @Test
    void updateEvent_WhenNotFound_ShouldThrowException() {

        UUID eventId = UUID.randomUUID();

        UpdateProductionEventRequestDto request =
                new UpdateProductionEventRequestDto();

        when(eventRepository.findById(eventId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.updateEvent(
                        eventId,
                        request));
    }

    @Test
    void deleteEvent_ShouldCallRepository() {

        UUID eventId = UUID.randomUUID();

        when(eventRepository.existsById(eventId))
                .thenReturn(true);

        service.deleteEvent(eventId);

        verify(eventRepository)
                .deleteById(eventId);
    }

    @Test
    void deleteEvent_WhenNotFound_ShouldThrowException() {

        UUID eventId = UUID.randomUUID();

        when(eventRepository.existsById(eventId))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteEvent(eventId));
    }

    @Test
    void getAllEvents_ShouldReturnList() {

        ProductionBatch batch =
                new ProductionBatch();

        batch.setBatchId(UUID.randomUUID());
        batch.setBatchCode("BATCH001");

        ProductionEvent event =
                new ProductionEvent();

        event.setEventId(UUID.randomUUID());
        event.setBatch(batch);

        when(eventRepository.findAll())
                .thenReturn(List.of(event));

        List<ProductionEventResponseDto> result =
                service.getAllEvents();

        assertEquals(
                1,
                result.size());
    }

    @Test
    void getEvents_ShouldReturnPage() {

        ProductionBatch batch =
                new ProductionBatch();

        batch.setBatchId(UUID.randomUUID());
        batch.setBatchCode("BATCH001");

        ProductionEvent event =
                new ProductionEvent();

        event.setEventId(UUID.randomUUID());
        event.setBatch(batch);

        Page<ProductionEvent> page =
                new PageImpl<>(List.of(event));

        when(eventRepository.findAll(
                any(Pageable.class)))
                .thenReturn(page);

        Page<ProductionEventResponseDto> response =
                service.getEvents(
                        0,
                        10,
                        "eventId",
                        "asc");

        assertEquals(
                1,
                response.getTotalElements());
    }

    @Test
    void getEventsByBatch_ShouldReturnPage() {

        UUID batchId = UUID.randomUUID();

        ProductionBatch batch =
                new ProductionBatch();

        batch.setBatchId(batchId);
        batch.setBatchCode("BATCH001");

        ProductionEvent event =
                new ProductionEvent();

        event.setEventId(UUID.randomUUID());
        event.setBatch(batch);

        Page<ProductionEvent> page =
                new PageImpl<>(List.of(event));

        when(eventRepository.findByBatch_BatchId(
                eq(batchId),
                any(Pageable.class)))
                .thenReturn(page);

        Page<ProductionEventResponseDto> response =
                service.getEventsByBatch(
                        batchId,
                        0,
                        10);

        assertEquals(
                1,
                response.getTotalElements());
    }
}