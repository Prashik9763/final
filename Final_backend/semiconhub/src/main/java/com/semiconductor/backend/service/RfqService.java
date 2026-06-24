package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateRfqRequestDto;
import com.semiconductor.backend.dto.request.UpdateRfqRequestDto;
import com.semiconductor.backend.dto.response.RfqResponseDto;

public interface RfqService {

    RfqResponseDto createRfq(
            CreateRfqRequestDto request);

    RfqResponseDto getRfqById(
            UUID rfqId);

    List<RfqResponseDto> getAllRfqs();

    RfqResponseDto updateRfq(
            UUID rfqId,
            UpdateRfqRequestDto request);

    void deleteRfq(
            UUID rfqId);

    Page<RfqResponseDto> getRfqs(
            int page,
            int size,
            String sortBy,
            String direction);
    List<RfqResponseDto> getRfqHistory();

    RfqResponseDto submitRfq(UUID rfqId);

    RfqResponseDto cancelRfq(UUID rfqId);

    String getRfqStatus(UUID rfqId);

    List<RfqResponseDto> searchRfqs(
            String keyword,
            String status);

    Object getRfqResponses(
            UUID rfqId);
}
