package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateStatusHistoryRequestDto;
import com.semiconductor.backend.dto.request.UpdateStatusHistoryRequestDto;
import com.semiconductor.backend.dto.response.StatusHistoryResponseDto;
import com.semiconductor.backend.entity.StatusHistory;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.StatusHistoryRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.serviceimpl.StatusHistoryServiceImpl;

@ExtendWith(MockitoExtension.class)
class StatusHistoryServiceImplTest {

    @Mock
    private StatusHistoryRepository repository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private StatusHistoryServiceImpl service;

    @Test
    void createStatusHistory_ShouldReturnResponse() {

        UUID userId = UUID.randomUUID();

        CreateStatusHistoryRequestDto request =
                new CreateStatusHistoryRequestDto();

        request.setUpdatedBy(userId);
        request.setEntityType("PROJECT");
        request.setEntityId(UUID.randomUUID());
        request.setOldStatus("PENDING");
        request.setNewStatus("APPROVED");

        User user = new User();
        user.setUserId(userId);
        user.setFullName("Admin");

        StatusHistory history =
                new StatusHistory();

        history.setHistoryId(UUID.randomUUID());
        history.setUpdatedBy(user);
        history.setEntityType("PROJECT");
        history.setEntityId(request.getEntityId());
        history.setOldStatus("PENDING");
        history.setNewStatus("APPROVED");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(repository.save(any(StatusHistory.class)))
                .thenReturn(history);

        StatusHistoryResponseDto response =
                service.createStatusHistory(request);

        assertNotNull(response);

        assertEquals(
                "APPROVED",
                response.getNewStatus());
    }

    @Test
    void createStatusHistory_WhenUserNotFound_ShouldThrowException() {

        UUID userId = UUID.randomUUID();

        CreateStatusHistoryRequestDto request =
                new CreateStatusHistoryRequestDto();

        request.setUpdatedBy(userId);

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createStatusHistory(request));
    }

    @Test
    void getStatusHistoryById_ShouldReturnResponse() {

        UUID historyId = UUID.randomUUID();

        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setFullName("Admin");

        StatusHistory history =
                new StatusHistory();

        history.setHistoryId(historyId);
        history.setUpdatedBy(user);

        when(repository.findById(historyId))
                .thenReturn(Optional.of(history));

        StatusHistoryResponseDto response =
                service.getStatusHistoryById(historyId);

        assertNotNull(response);

        assertEquals(
                historyId,
                response.getHistoryId());
    }

    @Test
    void getStatusHistoryById_WhenNotFound_ShouldThrowException() {

        UUID historyId = UUID.randomUUID();

        when(repository.findById(historyId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getStatusHistoryById(historyId));
    }

    @Test
    void updateStatusHistory_ShouldUpdateFields() {

        UUID historyId = UUID.randomUUID();

        User user = new User();
        user.setUserId(UUID.randomUUID());

        StatusHistory history =
                new StatusHistory();

        history.setHistoryId(historyId);
        history.setUpdatedBy(user);
        history.setOldStatus("OLD");
        history.setNewStatus("CURRENT");

        UpdateStatusHistoryRequestDto request =
                new UpdateStatusHistoryRequestDto();

        request.setOldStatus("UPDATED_OLD");
        request.setNewStatus("UPDATED_NEW");

        when(repository.findById(historyId))
                .thenReturn(Optional.of(history));

        when(repository.save(any(StatusHistory.class)))
                .thenReturn(history);

        StatusHistoryResponseDto response =
                service.updateStatusHistory(
                        historyId,
                        request);

        assertEquals(
                "UPDATED_NEW",
                response.getNewStatus());
    }

    @Test
    void deleteStatusHistory_ShouldCallRepository() {

        UUID historyId = UUID.randomUUID();

        when(repository.existsById(historyId))
                .thenReturn(true);

        service.deleteStatusHistory(historyId);

        verify(repository)
                .deleteById(historyId);
    }

    @Test
    void getAllStatusHistories_ShouldReturnList() {

        User user = new User();
        user.setUserId(UUID.randomUUID());

        StatusHistory history =
                new StatusHistory();

        history.setHistoryId(UUID.randomUUID());
        history.setUpdatedBy(user);

        when(repository.findAll())
                .thenReturn(
                        java.util.List.of(history));

        assertEquals(
                1,
                service.getAllStatusHistories().size());
    }
}