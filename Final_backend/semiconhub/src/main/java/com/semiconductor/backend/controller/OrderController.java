package com.semiconductor.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateOrderRequestDto;
import com.semiconductor.backend.dto.request.UpdateOrderStatusRequestDto;
import com.semiconductor.backend.dto.response.OrderResponseDto;
import com.semiconductor.backend.dto.response.OrderTrackingUpdateResponseDto;
import com.semiconductor.backend.service.OrderService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/orders")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponseDto>> createOrder(@Valid @RequestBody CreateOrderRequestDto request) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Order created successfully", orderService.createOrder(request)));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponseDto>> getOrderById(@PathVariable UUID orderId) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Order fetched successfully", orderService.getOrderById(orderId)));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<OrderResponseDto>>> getOrdersPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "orderDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Orders fetched successfully", orderService.getOrders(page, size, sortBy, direction)));
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<ApiResponse<OrderResponseDto>> updateOrderStatus(
            @PathVariable UUID orderId,
            @Valid @RequestBody UpdateOrderStatusRequestDto request) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Order status updated successfully", orderService.updateOrderStatus(orderId, request)));
    }

    @GetMapping("/{orderId}/tracking")
    public ResponseEntity<ApiResponse<List<OrderTrackingUpdateResponseDto>>> getTrackingUpdates(@PathVariable UUID orderId) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Order tracking fetched successfully", orderService.getOrderTrackingUpdates(orderId)));
    }
}
