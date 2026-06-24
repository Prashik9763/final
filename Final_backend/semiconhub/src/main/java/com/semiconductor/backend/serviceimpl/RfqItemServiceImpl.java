package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateRfqItemRequestDto;
import com.semiconductor.backend.dto.request.UpdateRfqItemRequestDto;
import com.semiconductor.backend.dto.response.RfqItemResponseDto;
import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.entity.RfqItem;
import com.semiconductor.backend.repository.ChipRepository;
import com.semiconductor.backend.repository.RfqItemRepository;
import com.semiconductor.backend.repository.RfqRepository;
import com.semiconductor.backend.service.RfqItemService;

@Service
@Transactional
public class RfqItemServiceImpl
        implements RfqItemService {

    private final RfqItemRepository rfqItemRepository;
    private final RfqRepository rfqRepository;
    private final ChipRepository chipRepository;

    public RfqItemServiceImpl(
            RfqItemRepository rfqItemRepository,
            RfqRepository rfqRepository,
            ChipRepository chipRepository) {

        this.rfqItemRepository = rfqItemRepository;
        this.rfqRepository = rfqRepository;
        this.chipRepository = chipRepository;
    }

    @Override
    public RfqItemResponseDto createRfqItem(
            CreateRfqItemRequestDto request) {

        Rfq rfq =
                rfqRepository.findById(
                        request.getRfqId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "RFQ not found"));

        Chip chip =
                chipRepository.findById(
                        request.getChipId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Chip not found"));

        RfqItem rfqItem =
                new RfqItem();

        rfqItem.setRfq(rfq);
        rfqItem.setChip(chip);
        rfqItem.setQuantity(request.getQuantity());
        rfqItem.setExpectedPrice(request.getExpectedPrice());

        return mapToResponse(
                rfqItemRepository.save(rfqItem));
    }

    @Override
    public RfqItemResponseDto getRfqItemById(
            UUID rfqItemId) {

        return mapToResponse(
                rfqItemRepository.findById(rfqItemId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "RFQ Item not found")));
    }

    @Override
    public List<RfqItemResponseDto> getAllRfqItems() {

        return rfqItemRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public RfqItemResponseDto updateRfqItem(
            UUID rfqItemId,
            UpdateRfqItemRequestDto request) {

        RfqItem rfqItem =
                rfqItemRepository.findById(rfqItemId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "RFQ Item not found"));

        
            rfqItem.setQuantity(request.getQuantity());
        
            rfqItem.setExpectedPrice(request.getExpectedPrice());
        

        return mapToResponse(
                rfqItemRepository.save(rfqItem));
    }

    @Override
    public void deleteRfqItem(
            UUID rfqItemId) {

        // ✅ FIX: prevent silent delete
        if (!rfqItemRepository.existsById(rfqItemId)) {
            throw new ResourceNotFoundException("RFQ Item not found");
        }

        rfqItemRepository.deleteById(rfqItemId);
    }

    @Override
    public List<RfqItemResponseDto> getRfqItemsByRfqId(UUID rfqId) {
        return rfqItemRepository.findByRfqRfqId(rfqId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private RfqItemResponseDto mapToResponse(
            RfqItem rfqItem) {

        RfqItemResponseDto dto =
                new RfqItemResponseDto();

        dto.setRfqItemId(rfqItem.getRfqItemId());
        dto.setRfqId(rfqItem.getRfq().getRfqId());
        dto.setChipId(rfqItem.getChip().getChipId());
        dto.setChipName(rfqItem.getChip().getChipName());
        dto.setQuantity(rfqItem.getQuantity());
        dto.setExpectedPrice(rfqItem.getExpectedPrice());

        return dto;
    }
}
