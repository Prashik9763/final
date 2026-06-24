package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateShipmentRequestDto;
import com.semiconductor.backend.dto.request.UpdateShipmentRequestDto;
import com.semiconductor.backend.dto.response.ShipmentResponseDto;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.entity.Shipment;
import com.semiconductor.backend.repository.RfqRepository;
import com.semiconductor.backend.repository.ShipmentRepository;
import com.semiconductor.backend.service.ShipmentService;

@Service
@Transactional
public class ShipmentServiceImpl implements ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final RfqRepository rfqRepository;
    private final CurrentUserContextService currentUserContextService;

    public ShipmentServiceImpl(
            ShipmentRepository shipmentRepository,
            RfqRepository rfqRepository,
            CurrentUserContextService currentUserContextService) {

        this.shipmentRepository = shipmentRepository;
        this.rfqRepository = rfqRepository;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public ShipmentResponseDto createShipment(CreateShipmentRequestDto request) {
        Rfq rfq = rfqRepository.findById(request.getRfqId())
                .orElseThrow(() -> new ResourceNotFoundException("RFQ not found"));

        if (request.getTrackingNumber() != null
                && shipmentRepository.existsByTrackingNumber(request.getTrackingNumber())) {
            throw new BadRequestException("Tracking number already exists");
        }

        Shipment shipment = new Shipment();
        shipment.setRfq(rfq);
        shipment.setTrackingNumber(request.getTrackingNumber());
        shipment.setLogisticsPartner(request.getLogisticsPartner());
        shipment.setShipmentStatus(request.getShipmentStatus());
        shipment.setShippedAt(request.getShippedAt());
        shipment.setDeliveredAt(request.getDeliveredAt());

        return mapToResponse(shipmentRepository.save(shipment));
    }

    @Override
    public ShipmentResponseDto getShipmentById(UUID shipmentId) {
        return mapToResponse(findScopedShipmentById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found")));
    }

    @Override
    public List<ShipmentResponseDto> getAllShipments() {
        return getScopedShipments().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public ShipmentResponseDto updateShipment(UUID shipmentId, UpdateShipmentRequestDto request) {
        Shipment shipment = findScopedShipmentById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));

        if (request.getLogisticsPartner() != null) {
            shipment.setLogisticsPartner(request.getLogisticsPartner());
        }
        if (request.getShipmentStatus() != null) {
            shipment.setShipmentStatus(request.getShipmentStatus());
        }
        if (request.getShippedAt() != null) {
            shipment.setShippedAt(request.getShippedAt());
        }
        if (request.getDeliveredAt() != null) {
            shipment.setDeliveredAt(request.getDeliveredAt());
        }

        return mapToResponse(shipmentRepository.save(shipment));
    }

    @Override
    public void deleteShipment(UUID shipmentId) {
        if (findScopedShipmentById(shipmentId).isEmpty()) {
            throw new ResourceNotFoundException("Shipment not found");
        }
        shipmentRepository.deleteById(shipmentId);
    }

    @Override
    public Page<ShipmentResponseDto> getShipments(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        if (currentUserContextService.isDistributor()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }
            return shipmentRepository.findByRfq_SupplierCompany_CompanyId(companyId, pageable)
                    .map(this::mapToResponse);
        }

        return shipmentRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    public ShipmentResponseDto getShipmentByTrackingNumber(String trackingNumber) {
        Shipment shipment = findScopedShipmentByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));
        return mapToResponse(shipment);
    }

    @Override
    public ShipmentResponseDto dispatchShipment(UUID shipmentId) {
        Shipment shipment = findScopedShipmentById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));
        if ("IN_TRANSIT".equals(shipment.getShipmentStatus())) {
            throw new BadRequestException("Shipment already dispatched");
        }

        shipment.setShipmentStatus("IN_TRANSIT");
        shipment.setShippedAt(java.time.LocalDateTime.now());
        return mapToResponse(shipmentRepository.save(shipment));
    }

    @Override
    public ShipmentResponseDto deliverShipment(UUID shipmentId) {
        Shipment shipment = findScopedShipmentById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));

        if (!"IN_TRANSIT".equals(shipment.getShipmentStatus())) {
            throw new BadRequestException("Shipment must be IN_TRANSIT before delivery");
        }

        shipment.setShipmentStatus("DELIVERED");
        shipment.setDeliveredAt(java.time.LocalDateTime.now());
        return mapToResponse(shipmentRepository.save(shipment));
    }

    private List<Shipment> getScopedShipments() {
        if (currentUserContextService.isDistributor()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }
            return shipmentRepository.findByRfq_SupplierCompany_CompanyId(companyId);
        }
        return shipmentRepository.findAll();
    }

    private Optional<Shipment> findScopedShipmentById(UUID shipmentId) {
        if (currentUserContextService.isDistributor()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Optional.empty();
            }
            return shipmentRepository.findByShipmentIdAndRfq_SupplierCompany_CompanyId(shipmentId, companyId);
        }
        return shipmentRepository.findById(shipmentId);
    }

    private Optional<Shipment> findScopedShipmentByTrackingNumber(String trackingNumber) {
        if (currentUserContextService.isDistributor()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Optional.empty();
            }
            return shipmentRepository.findByTrackingNumberAndRfq_SupplierCompany_CompanyId(trackingNumber, companyId);
        }
        return shipmentRepository.findByTrackingNumber(trackingNumber);
    }

    private ShipmentResponseDto mapToResponse(Shipment shipment) {
        ShipmentResponseDto dto = new ShipmentResponseDto();
        dto.setShipmentId(shipment.getShipmentId());
        if (shipment.getRfq() != null) {
            dto.setRfqId(shipment.getRfq().getRfqId());
        }
        dto.setTrackingNumber(shipment.getTrackingNumber());
        dto.setLogisticsPartner(shipment.getLogisticsPartner());
        dto.setShipmentStatus(shipment.getShipmentStatus());
        dto.setShippedAt(shipment.getShippedAt());
        dto.setDeliveredAt(shipment.getDeliveredAt());
        return dto;
    }
}
