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
import com.semiconductor.backend.dto.request.CreateAuditLogRequestDto;
import com.semiconductor.backend.dto.request.UpdateAuditLogRequestDto;
import com.semiconductor.backend.dto.response.AuditLogResponseDto;
import com.semiconductor.backend.entity.AuditLog;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.AuditLogRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.serviceimpl.AuditLogServiceImpl;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceImplTest {

    @Mock
    private AuditLogRepository repository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuditLogServiceImpl service;

    @Test
    void createAuditLog_ShouldReturnResponse() {

        UUID userId = UUID.randomUUID();

        CreateAuditLogRequestDto request =
                new CreateAuditLogRequestDto();

        request.setUserId(userId);
        request.setActionType("CREATE");
        request.setEntityType("COMPANY");
        request.setEntityId(UUID.randomUUID());
        request.setActionDetails("Company created");

        User user = new User();
        user.setUserId(userId);
        user.setFullName("Admin User");

        AuditLog auditLog =
                new AuditLog();

        auditLog.setAuditId(UUID.randomUUID());
        auditLog.setUser(user);
        auditLog.setActionType("CREATE");
        auditLog.setEntityType("COMPANY");
        auditLog.setEntityId(request.getEntityId());
        auditLog.setActionDetails("Company created");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(repository.save(any(AuditLog.class)))
                .thenReturn(auditLog);

        AuditLogResponseDto response =
                service.createAuditLog(request);

        assertNotNull(response);

        assertEquals(
                "CREATE",
                response.getActionType());

        verify(repository)
                .save(any(AuditLog.class));
    }

    @Test
    void createAuditLog_WhenUserNotFound_ShouldThrowException() {

        UUID userId = UUID.randomUUID();

        CreateAuditLogRequestDto request =
                new CreateAuditLogRequestDto();

        request.setUserId(userId);

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createAuditLog(request));
    }

    @Test
    void getAuditLogById_ShouldReturnResponse() {

        UUID auditId = UUID.randomUUID();

        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setFullName("Admin");

        AuditLog auditLog =
                new AuditLog();

        auditLog.setAuditId(auditId);
        auditLog.setUser(user);

        when(repository.findById(auditId))
                .thenReturn(Optional.of(auditLog));

        AuditLogResponseDto response =
                service.getAuditLogById(auditId);

        assertNotNull(response);

        assertEquals(
                auditId,
                response.getAuditId());
    }

    @Test
    void getAuditLogById_WhenNotFound_ShouldThrowException() {

        UUID auditId = UUID.randomUUID();

        when(repository.findById(auditId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getAuditLogById(auditId));
    }

    @Test
    void updateAuditLog_ShouldUpdateFields() {

        UUID auditId = UUID.randomUUID();

        User user = new User();
        user.setUserId(UUID.randomUUID());

        AuditLog auditLog =
                new AuditLog();

        auditLog.setAuditId(auditId);
        auditLog.setUser(user);
        auditLog.setActionType("OLD");

        UpdateAuditLogRequestDto request =
                new UpdateAuditLogRequestDto();

        request.setActionType("NEW");
        request.setActionDetails("Updated");

        when(repository.findById(auditId))
                .thenReturn(Optional.of(auditLog));

        when(repository.save(any(AuditLog.class)))
                .thenReturn(auditLog);

        AuditLogResponseDto response =
                service.updateAuditLog(
                        auditId,
                        request);

        assertEquals(
                "NEW",
                response.getActionType());
    }

    @Test
    void deleteAuditLog_ShouldCallRepository() {

        UUID auditId = UUID.randomUUID();
        AuditLog auditLog = new AuditLog();
        auditLog.setAuditId(auditId);

        when(repository.findById(auditId))
                .thenReturn(Optional.of(auditLog));

        service.deleteAuditLog(auditId);

        verify(repository)
                .delete(auditLog);
    }

    @Test
    void getAllAuditLogs_ShouldReturnList() {

        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setFullName("Admin");

        AuditLog auditLog =
                new AuditLog();

        auditLog.setAuditId(UUID.randomUUID());
        auditLog.setUser(user);

        when(repository.findAll())
                .thenReturn(
                        java.util.List.of(auditLog));

        assertEquals(
                1,
                service.getAllAuditLogs().size());
    }
}