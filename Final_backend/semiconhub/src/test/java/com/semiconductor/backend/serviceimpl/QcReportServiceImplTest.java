package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.never;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateQcReportRequestDto;
import com.semiconductor.backend.dto.request.UpdateQcReportRequestDto;
import com.semiconductor.backend.dto.response.QcReportResponseDto;
import com.semiconductor.backend.entity.ProductionBatch;
import com.semiconductor.backend.entity.QcReport;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.QcStatus;
import com.semiconductor.backend.repository.ProductionBatchRepository;
import com.semiconductor.backend.repository.QcReportRepository;
import com.semiconductor.backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class QcReportServiceImplTest {

    @Mock
    private QcReportRepository qcReportRepository;

    @Mock
    private ProductionBatchRepository batchRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private QcReportServiceImpl service;

    private QcReport buildQcReport() {

        ProductionBatch batch =
                new ProductionBatch();

        batch.setBatchId(
                UUID.randomUUID());

        batch.setBatchCode(
                "BATCH-001");

        User inspector =
                new User();

        inspector.setUserId(
                UUID.randomUUID());

        inspector.setFullName(
                "Inspector User");

        QcReport report =
                new QcReport();

        report.setQcReportId(
                UUID.randomUUID());

        report.setBatch(
                batch);

        report.setInspector(
                inspector);

        report.setQcStatus(
                QcStatus.PENDING);

        report.setDefectNotes(
                "No defects");

        return report;
    }

    @Test
    void createQcReport_ShouldReturnResponse() {

        UUID batchId = UUID.randomUUID();
        UUID inspectorId = UUID.randomUUID();

        CreateQcReportRequestDto request =
                new CreateQcReportRequestDto();

        request.setBatchId(batchId);
        request.setInspectorId(inspectorId);
        request.setQcStatus(
                QcStatus.PENDING);
        request.setDefectNotes(
                "Defect");

        ProductionBatch batch =
                new ProductionBatch();

        batch.setBatchId(batchId);
        batch.setBatchCode(
                "BATCH-001");

        User inspector =
                new User();

        inspector.setUserId(inspectorId);
        inspector.setFullName(
                "Inspector");

        QcReport report =
                buildQcReport();

        when(batchRepository.findById(batchId))
                .thenReturn(Optional.of(batch));

        when(userRepository.findById(inspectorId))
                .thenReturn(Optional.of(inspector));

        when(qcReportRepository.save(
                any(QcReport.class)))
                .thenReturn(report);

        QcReportResponseDto response =
                service.createQcReport(
                        request);

        assertNotNull(response);

        verify(qcReportRepository)
                .save(any(QcReport.class));
    }

    @Test
    void createQcReport_WhenBatchNotFound_ShouldThrowException() {

        UUID batchId = UUID.randomUUID();

        CreateQcReportRequestDto request =
                new CreateQcReportRequestDto();

        request.setBatchId(batchId);

        when(batchRepository.findById(batchId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createQcReport(
                        request));
    }

    @Test
    void createQcReport_WhenInspectorNotFound_ShouldThrowException() {

        UUID batchId = UUID.randomUUID();
        UUID inspectorId = UUID.randomUUID();

        CreateQcReportRequestDto request =
                new CreateQcReportRequestDto();

        request.setBatchId(batchId);
        request.setInspectorId(
                inspectorId);

        ProductionBatch batch =
                new ProductionBatch();

        when(batchRepository.findById(batchId))
                .thenReturn(Optional.of(batch));

        when(userRepository.findById(inspectorId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createQcReport(
                        request));
    }

    @Test
    void getQcReportById_ShouldReturnResponse() {

        UUID reportId = UUID.randomUUID();

        QcReport report =
                buildQcReport();

        report.setQcReportId(
                reportId);

        when(qcReportRepository.findById(reportId))
                .thenReturn(Optional.of(report));

        QcReportResponseDto response =
                service.getQcReportById(
                        reportId);

        assertNotNull(response);

        assertEquals(
                reportId,
                response.getQcReportId());
    }

    @Test
    void getQcReportById_WhenNotFound_ShouldThrowException() {

        UUID reportId = UUID.randomUUID();

        when(qcReportRepository.findById(reportId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getQcReportById(
                        reportId));
    }

    @Test
    void getAllQcReports_ShouldReturnList() {

        List<QcReport> reports =
                Arrays.asList(
                        buildQcReport(),
                        buildQcReport());

        when(qcReportRepository.findAll())
                .thenReturn(reports);

        List<QcReportResponseDto> response =
                service.getAllQcReports();

        assertEquals(
                2,
                response.size());
    }

    @Test
    void updateQcReport_ShouldUpdateFields() {

        UUID reportId = UUID.randomUUID();

        QcReport report =
                buildQcReport();

        report.setQcReportId(
                reportId);

        UpdateQcReportRequestDto request =
                new UpdateQcReportRequestDto();

        request.setQcStatus(
                QcStatus.PASSED);

        request.setDefectNotes(
                "Updated");

        when(qcReportRepository.findById(reportId))
                .thenReturn(Optional.of(report));

        when(qcReportRepository.save(
                any(QcReport.class)))
                .thenReturn(report);

        QcReportResponseDto response =
                service.updateQcReport(
                        reportId,
                        request);

        assertNotNull(response);

        assertEquals(
                QcStatus.PASSED,
                response.getQcStatus());
    }

    @Test
    void updateQcReport_WhenNotFound_ShouldThrowException() {

        UUID reportId = UUID.randomUUID();

        UpdateQcReportRequestDto request =
                new UpdateQcReportRequestDto();

        when(qcReportRepository.findById(reportId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.updateQcReport(
                        reportId,
                        request));
    }
    
    @Test
    void deleteQcReport_ShouldCallRepository() {

        UUID reportId = UUID.randomUUID();

        when(qcReportRepository.existsById(reportId))
                .thenReturn(true);

        service.deleteQcReport(reportId);

        verify(qcReportRepository)
                .deleteById(reportId);
    }
    
    @Test
    void deleteQcReport_WhenNotFound_ShouldThrowException() {

        UUID reportId = UUID.randomUUID();

        when(qcReportRepository.existsById(reportId))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteQcReport(reportId));

        verify(qcReportRepository, never())
                .deleteById(any());
    }

    @Test
    void getQcReports_ShouldReturnPagedResponse() {

        QcReport report =
                buildQcReport();

        Page<QcReport> pageData =
                new PageImpl<>(
                        List.of(report));

        when(qcReportRepository.findAll(
                any(PageRequest.class)))
                .thenReturn(pageData);

        Page<QcReportResponseDto> response =
                service.getQcReports(
                        0,
                        10,
                        "qcReportId",
                        "asc");

        assertNotNull(response);
        assertEquals(
                1,
                response.getTotalElements());
    }

    @Test
    void getQcReportsByBatch_ShouldReturnPagedResponse() {

        UUID batchId = UUID.randomUUID();

        QcReport report =
                buildQcReport();

        Page<QcReport> pageData =
                new PageImpl<>(
                        List.of(report));

        when(qcReportRepository.findByBatch_BatchId(
                eq(batchId),
                any(PageRequest.class)))
                .thenReturn(pageData);

        Page<QcReportResponseDto> response =
                service.getQcReportsByBatch(
                        batchId,
                        0,
                        10);

        assertNotNull(response);

        assertEquals(
                1,
                response.getTotalElements());
    }

    @Test
    void passQcReport_ShouldUpdateStatus() {

        UUID reportId = UUID.randomUUID();

        QcReport report =
                buildQcReport();

        report.setQcReportId(
                reportId);

        when(qcReportRepository.findById(reportId))
                .thenReturn(Optional.of(report));

        when(qcReportRepository.save(
                any(QcReport.class)))
                .thenReturn(report);

        QcReportResponseDto response =
                service.passQcReport(
                        reportId);

        assertNotNull(response);

        assertEquals(
                QcStatus.PASSED,
                response.getQcStatus());

        verify(qcReportRepository)
                .save(any(QcReport.class));
    }

    @Test
    void passQcReport_WhenNotFound_ShouldThrowException() {

        UUID reportId = UUID.randomUUID();

        when(qcReportRepository.findById(reportId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.passQcReport(
                        reportId));
    }

    @Test
    void failQcReport_ShouldUpdateStatus() {

        UUID reportId = UUID.randomUUID();

        QcReport report =
                buildQcReport();

        report.setQcReportId(
                reportId);

        when(qcReportRepository.findById(reportId))
                .thenReturn(Optional.of(report));

        when(qcReportRepository.save(
                any(QcReport.class)))
                .thenReturn(report);

        QcReportResponseDto response =
                service.failQcReport(
                        reportId);

        assertNotNull(response);

        assertEquals(
                QcStatus.FAILED,
                response.getQcStatus());

        verify(qcReportRepository)
                .save(any(QcReport.class));
    }

    @Test
    void failQcReport_WhenNotFound_ShouldThrowException() {

        UUID reportId = UUID.randomUUID();

        when(qcReportRepository.findById(reportId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.failQcReport(
                        reportId));
    }

    @Test
    void retestQcReport_ShouldUpdateStatus() {

        UUID reportId = UUID.randomUUID();

        QcReport report =
                buildQcReport();

        report.setQcReportId(
                reportId);

        when(qcReportRepository.findById(reportId))
                .thenReturn(Optional.of(report));

        when(qcReportRepository.save(
                any(QcReport.class)))
                .thenReturn(report);

        QcReportResponseDto response =
                service.retestQcReport(
                        reportId);

        assertNotNull(response);

        assertEquals(
                QcStatus.RETEST_REQUIRED,
                response.getQcStatus());

        verify(qcReportRepository)
                .save(any(QcReport.class));
    }


@Test
void retestQcReport_WhenNotFound_ShouldThrowException() {

    UUID reportId = UUID.randomUUID();

    when(qcReportRepository.findById(reportId))
            .thenReturn(Optional.empty());

    assertThrows(
            ResourceNotFoundException.class,
            () -> service.retestQcReport(reportId));
}

}