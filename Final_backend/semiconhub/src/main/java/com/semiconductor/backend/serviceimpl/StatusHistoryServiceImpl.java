package com.semiconductor.backend.serviceimpl;


import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateStatusHistoryRequestDto;
import com.semiconductor.backend.dto.request.UpdateStatusHistoryRequestDto;
import com.semiconductor.backend.dto.response.StatusHistoryResponseDto;
import com.semiconductor.backend.entity.StatusHistory;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.StatusHistoryRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.StatusHistoryService;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StatusHistoryServiceImpl
        implements StatusHistoryService {

    private final StatusHistoryRepository repository;
    private final UserRepository userRepository;

    public StatusHistoryServiceImpl(
            StatusHistoryRepository repository,
            UserRepository userRepository) {

        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Override
    public StatusHistoryResponseDto createStatusHistory(
            CreateStatusHistoryRequestDto request) {

        User user =
                userRepository.findById(
                        request.getUpdatedBy())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"));

        StatusHistory history =
                new StatusHistory();

        history.setEntityType(request.getEntityType());
        history.setEntityId(request.getEntityId());
        history.setOldStatus(request.getOldStatus());
        history.setNewStatus(request.getNewStatus());
        history.setUpdatedBy(user);

        history.setUpdatedAt(LocalDateTime.now());
        return mapToResponse(
                repository.save(history));
    }

    @Override
    public StatusHistoryResponseDto getStatusHistoryById(
            UUID historyId) {

        return mapToResponse(
                repository.findById(historyId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Status history not found")));
    }

    @Override
    public List<StatusHistoryResponseDto>
            getAllStatusHistories() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public StatusHistoryResponseDto updateStatusHistory(
            UUID historyId,
            UpdateStatusHistoryRequestDto request) {

        StatusHistory history =
                repository.findById(historyId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Status history not found"));

        if (request.getOldStatus() != null) {
            history.setOldStatus(request.getOldStatus());
        }

        if (request.getNewStatus() != null) {
            history.setNewStatus(request.getNewStatus());
        }
        
        history.setUpdatedAt(LocalDateTime.now());

        return mapToResponse(
                repository.save(history));
    }

    @Override
    public void deleteStatusHistory(
            UUID historyId) {

        if (!repository.existsById(historyId)) {
            throw new ResourceNotFoundException(
                    "Status history not found");
        }

        repository.deleteById(historyId);
    }

    @Override
    public List<StatusHistoryResponseDto> getStatusHistoryByEntity(String entityType, UUID entityId) {
        return repository.findByEntityTypeAndEntityIdOrderByUpdatedAtDesc(entityType, entityId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private StatusHistoryResponseDto mapToResponse(
            StatusHistory history) {

        StatusHistoryResponseDto dto =
                new StatusHistoryResponseDto();

        dto.setHistoryId(history.getHistoryId());
        dto.setEntityType(history.getEntityType());
        dto.setEntityId(history.getEntityId());
        dto.setOldStatus(history.getOldStatus());
        dto.setNewStatus(history.getNewStatus());
        dto.setUpdatedBy(history.getUpdatedBy().getUserId());
        dto.setUpdatedByName(history.getUpdatedBy().getFullName());
        dto.setUpdatedAt(history.getUpdatedAt());

        return dto;
    }
}

