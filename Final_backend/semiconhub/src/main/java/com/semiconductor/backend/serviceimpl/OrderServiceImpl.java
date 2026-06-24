package com.semiconductor.backend.serviceimpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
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
import com.semiconductor.backend.dto.request.CreateOrderRequestDto;
import com.semiconductor.backend.dto.request.UpdateOrderStatusRequestDto;
import com.semiconductor.backend.dto.response.OrderResponseDto;
import com.semiconductor.backend.dto.response.OrderTrackingUpdateResponseDto;
import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.entity.CustomerOrder;
import com.semiconductor.backend.entity.Inventory;
import com.semiconductor.backend.entity.OrderTrackingUpdate;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.OrderStatus;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.CustomerOrderRepository;
import com.semiconductor.backend.repository.InventoryRepository;
import com.semiconductor.backend.repository.OrderTrackingUpdateRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.ManufacturerNotificationDispatcher;
import com.semiconductor.backend.service.OrderService;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final CustomerOrderRepository orderRepository;
    private final OrderTrackingUpdateRepository trackingRepository;
    private final InventoryRepository inventoryRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final CurrentUserContextService currentUserContextService;
    private final ManufacturerNotificationDispatcher notificationDispatcher;

    public OrderServiceImpl(
            CustomerOrderRepository orderRepository,
            OrderTrackingUpdateRepository trackingRepository,
            InventoryRepository inventoryRepository,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            CurrentUserContextService currentUserContextService,
            ManufacturerNotificationDispatcher notificationDispatcher) {

        this.orderRepository = orderRepository;
        this.trackingRepository = trackingRepository;
        this.inventoryRepository = inventoryRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.currentUserContextService = currentUserContextService;
        this.notificationDispatcher = notificationDispatcher;
    }

    @Override
    public OrderResponseDto createOrder(CreateOrderRequestDto request) {
        if (request.getInventoryId() == null) {
            throw new BadRequestException("Inventory id is required");
        }
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new BadRequestException("Quantity must be greater than zero");
        }

        UUID buyerCompanyId = currentUserContextService.getCurrentCompanyId();
        if (buyerCompanyId == null) {
            throw new BadRequestException("Buyer company context is missing");
        }

        Inventory inventory = inventoryRepository.findById(request.getInventoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));

        Integer availableQuantity = inventory.getQuantity() != null ? inventory.getQuantity() : 0;
        if (availableQuantity < request.getQuantity()) {
            throw new BadRequestException("Requested quantity is not available");
        }

        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(generateOrderNumber());
        order.setBuyerCompany(companyRepository.findById(buyerCompanyId)
                .orElseThrow(() -> new ResourceNotFoundException("Buyer company not found")));
        order.setDistributorCompany(inventory.getDistributorCompany());
        order.setInventory(inventory);
        order.setChip(inventory.getChip());
        order.setQuantity(request.getQuantity());
        order.setUnitPrice(inventory.getUnitPrice() != null ? inventory.getUnitPrice() : BigDecimal.ZERO);
        order.setTotalAmount(order.getUnitPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP));
        order.setCurrentStatus(OrderStatus.ORDER_RECEIVED);
        order.setTrackingNumber(generateTrackingNumber(null));
        order.setLogisticsPartner(defaultLogisticsPartner(inventory));
        order.setTrackingUrl(generateTrackingUrl(order.getTrackingNumber()));
        order.setShippingNotes(defaultShippingNotes(order));
        order.setShippingAddress(request.getShippingAddress());
        order.setOrderDate(LocalDateTime.now());
        order.setLastUpdatedAt(LocalDateTime.now());

        CustomerOrder savedOrder = orderRepository.save(order);

        saveTrackingUpdate(savedOrder, OrderStatus.ORDER_RECEIVED, null, null, null, "Order placed by buyer");

        notifyDistributor(savedOrder, "New order received", "Order " + savedOrder.getOrderNumber() + " has been placed for " + chipLabel(savedOrder.getChip()) + ".", "ORDER");
        notifyBuyer(savedOrder, "Order confirmed", "Your order " + savedOrder.getOrderNumber() + " has been submitted successfully.", "ORDER");

        return mapToResponse(savedOrder);
    }

    @Override
    public OrderResponseDto getOrderById(UUID orderId) {
        return mapToResponse(findScopedOrder(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found")));
    }

    @Override
    public Page<OrderResponseDto> getOrders(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        if (currentUserContextService.isAdmin()) {
            return orderRepository.findAll(pageable).map(this::mapToResponse);
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return Page.empty(pageable);
        }

        if (currentUserContextService.isDistributor()) {
            return orderRepository.findByDistributorCompany_CompanyId(companyId, pageable).map(this::mapToResponse);
        }

        return orderRepository.findByBuyerCompany_CompanyId(companyId, pageable).map(this::mapToResponse);
    }

    @Override
    public OrderResponseDto updateOrderStatus(UUID orderId, UpdateOrderStatusRequestDto request) {
        CustomerOrder order = findScopedOrder(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        OrderStatus previousStatus = order.getCurrentStatus();
        OrderStatus nextStatus = request.getOrderStatus() != null
                ? parseOrderStatus(request.getOrderStatus())
                : previousStatus;

        order.setCurrentStatus(nextStatus);

        order.setTrackingNumber(generateTrackingNumber(request.getTrackingNumber() != null ? request.getTrackingNumber() : order.getTrackingNumber()));
        order.setLogisticsPartner(request.getLogisticsPartner() != null ? request.getLogisticsPartner() : defaultLogisticsPartner(order.getInventory()));
        order.setTrackingUrl(request.getTrackingUrl() != null ? request.getTrackingUrl() : generateTrackingUrl(order.getTrackingNumber()));
        order.setShippingNotes(request.getShippingNotes() != null ? request.getShippingNotes() : defaultShippingNotes(order));

        if (OrderStatus.DELIVERED.equals(nextStatus)) {
            order.setDeliveredAt(LocalDateTime.now());
        }

        if (OrderStatus.PROCESSING.equals(nextStatus)
                && !OrderStatus.PROCESSING.equals(previousStatus)) {
            reserveInventory(order);
        }

        if (OrderStatus.CANCELLED.equals(nextStatus)
                && !OrderStatus.CANCELLED.equals(previousStatus)
                && !OrderStatus.DELIVERED.equals(previousStatus)
                && hasReservedInventory(previousStatus)) {
            replenishInventory(order);
        }

        CustomerOrder savedOrder = orderRepository.save(order);
        saveTrackingUpdate(savedOrder, nextStatus, request.getTrackingLocation(), request.getTrackingNumber(), request.getLogisticsPartner(), request.getShippingNotes());

        notifyBuyer(savedOrder, "Order status updated", "Order " + savedOrder.getOrderNumber() + " moved to " + displayStatus(nextStatus) + ".", "ORDER");
        return mapToResponse(savedOrder);
    }

    @Override
    public List<OrderTrackingUpdateResponseDto> getOrderTrackingUpdates(UUID orderId) {
        CustomerOrder order = findScopedOrder(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        return trackingRepository.findByOrder_OrderIdOrderByUpdatedAtDesc(order.getOrderId())
                .stream()
                .map(this::mapTrackingToResponse)
                .collect(Collectors.toList());
    }

    private void replenishInventory(CustomerOrder order) {
        Inventory inventory = order.getInventory();
        if (inventory == null) {
            return;
        }

        inventory.setQuantity((inventory.getQuantity() != null ? inventory.getQuantity() : 0) + order.getQuantity());
        updateInventoryStatusFromQuantity(inventory);
        inventoryRepository.save(inventory);
    }

    private void reserveInventory(CustomerOrder order) {
        Inventory inventory = order.getInventory();
        if (inventory == null) {
            return;
        }

        Integer currentQuantity = inventory.getQuantity() != null ? inventory.getQuantity() : 0;
        Integer requestedQuantity = order.getQuantity() != null ? order.getQuantity() : 0;

        if (requestedQuantity <= 0) {
            return;
        }
        if (currentQuantity < requestedQuantity) {
            throw new BadRequestException("Requested quantity is not available");
        }

        inventory.setQuantity(currentQuantity - requestedQuantity);
        updateInventoryStatusFromQuantity(inventory);
        inventoryRepository.save(inventory);
    }

    private void updateInventoryStatusFromQuantity(Inventory inventory) {
        Integer quantity = inventory.getQuantity() != null ? inventory.getQuantity() : 0;

        if (quantity < 50) {
            inventory.setInventoryStatus("OUT_OF_STOCK");
        } else if (quantity <= 500) {
            inventory.setInventoryStatus("LIMITED");
        } else {
            inventory.setInventoryStatus("AVAILABLE");
        }
    }

    private boolean hasReservedInventory(OrderStatus status) {
        if (status == null) {
            return false;
        }
        return status.ordinal() >= OrderStatus.PROCESSING.ordinal();
    }

    private void saveTrackingUpdate(
            CustomerOrder order,
            OrderStatus status,
            String location,
            String trackingNumber,
            String logisticsPartner,
            String notes) {

        OrderTrackingUpdate update = new OrderTrackingUpdate();
        update.setOrder(order);
        update.setTrackingStatus(status);
        update.setLocation(location);
        update.setTrackingNumber(trackingNumber != null ? trackingNumber : order.getTrackingNumber());
        update.setLogisticsPartner(logisticsPartner != null ? logisticsPartner : order.getLogisticsPartner());
        update.setNotes(notes);
        update.setUpdatedBy(resolveCurrentUser());
        update.setUpdatedAt(LocalDateTime.now());
        trackingRepository.save(update);
    }

    private User resolveCurrentUser() {
        String email = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() != null
                ? org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName()
                : null;
        if (email == null || email.isBlank()) {
            return null;
        }
        return userRepository.findByEmail(email).orElse(null);
    }

    private void notifyDistributor(CustomerOrder order, String title, String description, String type) {
        if (order.getDistributorCompany() != null) {
            notificationDispatcher.notifyCompanyUsers(order.getDistributorCompany().getCompanyId(), title, description, type);
        }
    }

    private void notifyBuyer(CustomerOrder order, String title, String description, String type) {
        if (order.getBuyerCompany() != null) {
            notificationDispatcher.notifyCompanyUsers(order.getBuyerCompany().getCompanyId(), title, description, type);
        }
    }

    private String generateOrderNumber() {
        String compact = UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
        return "ORD-" + compact;
    }

    private String generateTrackingNumber(String currentTrackingNumber) {
        if (currentTrackingNumber != null && !currentTrackingNumber.isBlank()) {
            return currentTrackingNumber;
        }
        String compact = UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
        return "TRK-" + compact;
    }

    private String generateTrackingUrl(String trackingNumber) {
        if (trackingNumber == null || trackingNumber.isBlank()) {
            return null;
        }
        return "https://tracking.semiconhub.local/" + trackingNumber;
    }

    private String defaultLogisticsPartner(Inventory inventory) {
        if (inventory != null && inventory.getDistributorCompany() != null && inventory.getDistributorCompany().getCompanyName() != null) {
            return inventory.getDistributorCompany().getCompanyName() + " Logistics";
        }
        return "Distributor Logistics";
    }

    private String defaultShippingNotes(CustomerOrder order) {
        return "Auto-generated fulfillment for " + (order.getOrderNumber() != null ? order.getOrderNumber() : "new order");
    }

    private OrderStatus parseOrderStatus(String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase(Locale.ROOT).replace(' ', '_').replace('-', '_');
        try {
            return OrderStatus.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Unsupported order status: " + status);
        }
    }

    private String displayStatus(OrderStatus status) {
        return status == null ? "" : status.name().replace('_', ' ').toLowerCase(Locale.ROOT);
    }

    private String chipLabel(Chip chip) {
        if (chip == null) {
            return "product";
        }
        return chip.getChipName() != null ? chip.getChipName() : "product";
    }

    private java.util.Optional<CustomerOrder> findScopedOrder(UUID orderId) {
        if (currentUserContextService.isAdmin()) {
            return orderRepository.findById(orderId);
        }

        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return java.util.Optional.empty();
        }

        if (currentUserContextService.isDistributor()) {
            return orderRepository.findByOrderIdAndDistributorCompany_CompanyId(orderId, companyId);
        }

        return orderRepository.findByOrderIdAndBuyerCompany_CompanyId(orderId, companyId);
    }

    private OrderResponseDto mapToResponse(CustomerOrder order) {
        OrderResponseDto dto = new OrderResponseDto();
        dto.setOrderId(order.getOrderId());
        dto.setOrderNumber(order.getOrderNumber());
        if (order.getBuyerCompany() != null) {
            dto.setBuyerCompanyId(order.getBuyerCompany().getCompanyId());
            dto.setBuyerCompanyName(order.getBuyerCompany().getCompanyName());
        }
        if (order.getDistributorCompany() != null) {
            dto.setDistributorCompanyId(order.getDistributorCompany().getCompanyId());
            dto.setDistributorCompanyName(order.getDistributorCompany().getCompanyName());
        }
        if (order.getInventory() != null) {
            dto.setInventoryId(order.getInventory().getInventoryId());
        }
        if (order.getChip() != null) {
            dto.setChipId(order.getChip().getChipId());
            dto.setChipName(order.getChip().getChipName());
            dto.setChipType(order.getChip().getChipType() != null ? order.getChip().getChipType().name() : null);
        }
        dto.setQuantity(order.getQuantity());
        dto.setUnitPrice(order.getUnitPrice());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setCurrentStatus(order.getCurrentStatus() != null ? order.getCurrentStatus().name() : null);
        dto.setTrackingNumber(order.getTrackingNumber());
        dto.setLogisticsPartner(order.getLogisticsPartner());
        dto.setTrackingUrl(order.getTrackingUrl());
        dto.setShippingNotes(order.getShippingNotes());
        dto.setShippingAddress(order.getShippingAddress());
        dto.setOrderDate(order.getOrderDate());
        dto.setLastUpdatedAt(order.getLastUpdatedAt());
        dto.setDeliveredAt(order.getDeliveredAt());

        List<OrderTrackingUpdate> trackingUpdates = trackingRepository.findByOrder_OrderIdOrderByUpdatedAtDesc(order.getOrderId());
        if (!trackingUpdates.isEmpty()) {
            OrderTrackingUpdate latest = trackingUpdates.get(0);
            dto.setLatestTrackingStatus(latest.getTrackingStatus() != null ? latest.getTrackingStatus().name() : null);
            dto.setLatestTrackingLocation(latest.getLocation());
            dto.setLatestTrackingNotes(latest.getNotes());
            dto.setLatestTrackingAt(latest.getUpdatedAt());
            if (dto.getTrackingNumber() == null) {
                dto.setTrackingNumber(latest.getTrackingNumber());
            }
            if (dto.getLogisticsPartner() == null) {
                dto.setLogisticsPartner(latest.getLogisticsPartner());
            }
        }
        return dto;
    }

    private OrderTrackingUpdateResponseDto mapTrackingToResponse(OrderTrackingUpdate update) {
        OrderTrackingUpdateResponseDto dto = new OrderTrackingUpdateResponseDto();
        dto.setTrackingUpdateId(update.getTrackingUpdateId());
        dto.setOrderId(update.getOrder() != null ? update.getOrder().getOrderId() : null);
        dto.setTrackingStatus(update.getTrackingStatus() != null ? update.getTrackingStatus().name() : null);
        dto.setLocation(update.getLocation());
        dto.setTrackingNumber(update.getTrackingNumber());
        dto.setLogisticsPartner(update.getLogisticsPartner());
        dto.setNotes(update.getNotes());
        dto.setUpdatedAt(update.getUpdatedAt());
        if (update.getUpdatedBy() != null) {
            dto.setUpdatedBy(update.getUpdatedBy().getUserId());
            dto.setUpdatedByName(update.getUpdatedBy().getFullName());
        }
        return dto;
    }
}
