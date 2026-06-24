package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;

import com.semiconductor.backend.dto.request.CreateChipRequestDto;
import com.semiconductor.backend.dto.request.UpdateChipRequestDto;
import com.semiconductor.backend.dto.response.ChipResponseDto;
import com.semiconductor.backend.enums.ChipType;

public interface ChipService {

    ChipResponseDto createChip(
            CreateChipRequestDto request);

    ChipResponseDto getChipById(
            UUID chipId);

    List<ChipResponseDto> getAllChips();

    ChipResponseDto updateChip(
            UUID chipId,
            UpdateChipRequestDto request);

    void deleteChip(
            UUID chipId);
    
    Page<ChipResponseDto> getChips(
            int page,
            int size,
            String sortBy,
            String direction);

    Page<ChipResponseDto> searchChips(
            String keyword,
            int page,
            int size);

    Page<ChipResponseDto> getChipsByCompany(
            UUID companyId,
            int page,
            int size);
    
    Page<ChipResponseDto> getChipsByType(
            ChipType chipType,
            int page,
            int size);

    List<ChipResponseDto> getActiveChips();

    Page<ChipResponseDto> getMarketplaceChips(String keyword, ChipType chipType, int page, int size);
}
