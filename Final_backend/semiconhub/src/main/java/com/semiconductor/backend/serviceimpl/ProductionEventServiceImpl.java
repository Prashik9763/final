package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateProductionEventRequestDto;
import com.semiconductor.backend.dto.request.UpdateProductionEventRequestDto;
import com.semiconductor.backend.dto.response.ProductionEventResponseDto;
import com.semiconductor.backend.entity.ProductionBatch;
import com.semiconductor.backend.entity.ProductionEvent;
import com.semiconductor.backend.repository.ProductionBatchRepository;
import com.semiconductor.backend.repository.ProductionEventRepository;
import com.semiconductor.backend.service.ProductionEventService;

@Service
@Transactional
public class ProductionEventServiceImpl
        implements ProductionEventService {

    private final ProductionEventRepository eventRepository;
    private final ProductionBatchRepository batchRepository;
    private final CurrentUserContextService currentUserContextService;

    public ProductionEventServiceImpl(
            ProductionEventRepository eventRepository,
            ProductionBatchRepository batchRepository,
            CurrentUserContextService currentUserContextService) {

        this.eventRepository = eventRepository;
        this.batchRepository = batchRepository;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public ProductionEventResponseDto createEvent(
            CreateProductionEventRequestDto request) {

        ProductionBatch batch = findScopedBatch(request.getBatchId());

        ProductionEvent event =
                new ProductionEvent();

        event.setBatch(batch);
        event.setEventDescription(
                request.getEventDescription());

        return mapToResponse(
                eventRepository.save(event));
    }

    @Override
    public ProductionEventResponseDto getEventById(
            UUID eventId) {

        return mapToResponse(findScopedEvent(eventId));
    }

    @Override
    public List<ProductionEventResponseDto> getAllEvents() {

        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }
            return eventRepository.findByBatch_ManufacturerCompany_CompanyId(companyId, Pageable.unpaged())
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }

        return eventRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProductionEventResponseDto updateEvent(
            UUID eventId,
            UpdateProductionEventRequestDto request) {

        ProductionEvent event = findScopedEvent(eventId);

        if (request.getEventDescription() != null) {

            event.setEventDescription(
                    request.getEventDescription());
        }

        return mapToResponse(
                eventRepository.save(event));
    }

    @Override
    public void deleteEvent(UUID eventId) {

        ProductionEvent event = findScopedEvent(eventId);
        eventRepository.delete(event);
    }

    @Override
    public Page<ProductionEventResponseDto> getEvents(
            int page,
            int size,
            String sortBy,
            String direction) {

        // Page validation
        if (page < 0) {
            throw new BadRequestException(
                    "Page number cannot be negative");
        }

        // Size validation
        if (size <= 0) {
            throw new BadRequestException(
                    "Page size must be greater than zero");
        }

        // Allowed sort fields
        List<String> allowedFields =
                List.of(
                        "eventId",
                        "eventDescription",
                        "createdAt",
                        "updatedAt");

        if (!allowedFields.contains(sortBy)) {
            throw new BadRequestException(
                    "Invalid sort field");
        }

        // Direction validation
        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {

            throw new BadRequestException(
                    "Direction must be asc or desc");
        }

        Sort sort =
                direction.equalsIgnoreCase("desc")
                        ? Sort.by(sortBy).descending()
                        : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(page, size, sort);

        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }
            return eventRepository
                    .findByBatch_ManufacturerCompany_CompanyId(companyId, pageable)
                    .map(this::mapToResponse);
        }

        return eventRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    public Page<ProductionEventResponseDto> getEventsByBatch(
            UUID batchId,
            int page,
            int size) {

        if (page < 0) {
            throw new BadRequestException(
                    "Page number cannot be negative");
        }

        if (size <= 0) {
            throw new BadRequestException(
                    "Page size must be greater than zero");
        }

        Pageable pageable =
                PageRequest.of(page, size);

        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }
            return eventRepository
                    .findByBatch_BatchIdAndBatch_ManufacturerCompany_CompanyId(
                            batchId,
                            companyId,
                            pageable)
                    .map(this::mapToResponse);
        }

        return eventRepository.findByBatch_BatchId(batchId, pageable).map(this::mapToResponse);
    }

    private ProductionEventResponseDto mapToResponse(
            ProductionEvent event) {

        ProductionEventResponseDto dto =
                new ProductionEventResponseDto();

        dto.setEventId(event.getEventId());
        dto.setBatchId(event.getBatch().getBatchId());
        dto.setBatchCode(event.getBatch().getBatchCode());
        dto.setEventDescription(event.getEventDescription());

        return dto;
    }

    private ProductionBatch findScopedBatch(UUID batchId) {
        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                throw new ResourceNotFoundException("Batch not found");
            }
            return batchRepository.findByBatchIdAndManufacturerCompany_CompanyId(batchId, companyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));
        }

        return batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));
    }

    private ProductionEvent findScopedEvent(UUID eventId) {
        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                throw new ResourceNotFoundException("Event not found");
            }
            return eventRepository.findByEventIdAndBatch_ManufacturerCompany_CompanyId(eventId, companyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        }

        return eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
    }
}
   
