package com.semiconductor.backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateOrderRequestDto;
import com.semiconductor.backend.dto.request.UpdateOrderStatusRequestDto;
import com.semiconductor.backend.dto.response.OrderResponseDto;
import com.semiconductor.backend.dto.response.OrderTrackingUpdateResponseDto;

public interface OrderService {

    OrderResponseDto createOrder(CreateOrderRequestDto request);

    OrderResponseDto getOrderById(UUID orderId);

    Page<OrderResponseDto> getOrders(int page, int size, String sortBy, String direction);

    OrderResponseDto updateOrderStatus(UUID orderId, UpdateOrderStatusRequestDto request);

    List<OrderTrackingUpdateResponseDto> getOrderTrackingUpdates(UUID orderId);
}
