package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import com.semiconductor.backend.dto.request.CreateStatusHistoryRequestDto;
import com.semiconductor.backend.dto.request.UpdateStatusHistoryRequestDto;
import com.semiconductor.backend.dto.response.StatusHistoryResponseDto;

public interface StatusHistoryService {

    StatusHistoryResponseDto createStatusHistory(
            CreateStatusHistoryRequestDto request);

    StatusHistoryResponseDto getStatusHistoryById(
            UUID historyId);

    List<StatusHistoryResponseDto> getAllStatusHistories();

    StatusHistoryResponseDto updateStatusHistory(
            UUID historyId,
            UpdateStatusHistoryRequestDto request);

    void deleteStatusHistory(
            UUID historyId);

    List<StatusHistoryResponseDto> getStatusHistoryByEntity(String entityType, UUID entityId);
}

