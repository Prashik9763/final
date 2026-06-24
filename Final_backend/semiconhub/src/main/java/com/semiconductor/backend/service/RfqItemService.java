package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import com.semiconductor.backend.dto.request.CreateRfqItemRequestDto;
import com.semiconductor.backend.dto.request.UpdateRfqItemRequestDto;
import com.semiconductor.backend.dto.response.RfqItemResponseDto;

public interface RfqItemService {

    RfqItemResponseDto createRfqItem(
            CreateRfqItemRequestDto request);

    RfqItemResponseDto getRfqItemById(
            UUID rfqItemId);

    List<RfqItemResponseDto> getAllRfqItems();

    RfqItemResponseDto updateRfqItem(
            UUID rfqItemId,
            UpdateRfqItemRequestDto request);

    void deleteRfqItem(
            UUID rfqItemId);

    List<RfqItemResponseDto> getRfqItemsByRfqId(UUID rfqId);
}

