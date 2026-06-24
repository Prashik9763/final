package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateQuotationRequestDto;
import com.semiconductor.backend.dto.request.UpdateQuotationRequestDto;
import com.semiconductor.backend.dto.response.QuotationResponseDto;

public interface QuotationService {

    QuotationResponseDto createQuotation(
            CreateQuotationRequestDto request);

    QuotationResponseDto getQuotationById(
            UUID quotationId);

    List<QuotationResponseDto> getAllQuotations();

    QuotationResponseDto updateQuotation(
            UUID quotationId,
            UpdateQuotationRequestDto request);

    void deleteQuotation(
            UUID quotationId);

    Page<QuotationResponseDto> getQuotations(
            int page,
            int size,
            String sortBy,
            String direction);
    
    QuotationResponseDto submitQuotation(
            UUID quotationId);

    QuotationResponseDto approveQuotation(
            UUID quotationId);

    QuotationResponseDto rejectQuotation(
            UUID quotationId);

    List<QuotationResponseDto> getQuotationsByRfq(
            UUID rfqId);
}

