package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateQcReportRequestDto;
import com.semiconductor.backend.dto.request.UpdateQcReportRequestDto;
import com.semiconductor.backend.dto.response.QcReportResponseDto;
import com.semiconductor.backend.entity.AnalyticsReport;
import com.semiconductor.backend.entity.ProductionBatch;
import com.semiconductor.backend.entity.QcReport;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.QcStatus;
import com.semiconductor.backend.repository.AnalyticsReportRepository;
import com.semiconductor.backend.repository.ProductionBatchRepository;
import com.semiconductor.backend.repository.QcReportRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.ManufacturerNotificationDispatcher;
import com.semiconductor.backend.service.QcReportService;

@Service
@Transactional
public class QcReportServiceImpl
        implements QcReportService {

    private final QcReportRepository qcReportRepository;
    private final ProductionBatchRepository batchRepository;
    private final UserRepository userRepository;
    private final AnalyticsReportRepository analyticsReportRepository;
    private final ManufacturerNotificationDispatcher notificationDispatcher;
    private final CurrentUserContextService currentUserContextService;

    public QcReportServiceImpl(
            QcReportRepository qcReportRepository,
            ProductionBatchRepository batchRepository,
            UserRepository userRepository,
            AnalyticsReportRepository analyticsReportRepository,
            ManufacturerNotificationDispatcher notificationDispatcher,
            CurrentUserContextService currentUserContextService) {

        this.qcReportRepository = qcReportRepository;
        this.batchRepository = batchRepository;
        this.userRepository = userRepository;
        this.analyticsReportRepository = analyticsReportRepository;
        this.notificationDispatcher = notificationDispatcher;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public QcReportResponseDto createQcReport(
            CreateQcReportRequestDto request) {

        ProductionBatch batch = findScopedBatch(request.getBatchId());

        User inspector =
                userRepository.findById(
                        request.getInspectorId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Inspector not found"));

        QcReport report =
                new QcReport();

        report.setBatch(batch);
        report.setInspector(inspector);
        report.setQcStatus(request.getQcStatus());
        report.setDefectNotes(request.getDefectNotes());

        QcReport savedReport = qcReportRepository.save(report);
        notifyQcUpdate(savedReport, "QC report created");

        return mapToResponse(savedReport);
    }

    @Override
    public QcReportResponseDto getQcReportById(
            UUID qcReportId) {

        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                throw new ResourceNotFoundException("QC Report not found");
            }
            return mapToResponse(
                    qcReportRepository.findByQcReportIdAndBatch_ManufacturerCompany_CompanyId(qcReportId, companyId)
                            .orElseThrow(() -> new ResourceNotFoundException("QC Report not found")));
        }

        return mapToResponse(
                qcReportRepository.findById(qcReportId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "QC Report not found")));
    }

    @Override
    public List<QcReportResponseDto> getAllQcReports() {

        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }
            return qcReportRepository.findByBatch_ManufacturerCompany_CompanyId(companyId, Pageable.unpaged())
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }

        return qcReportRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public QcReportResponseDto updateQcReport(
            UUID qcReportId,
            UpdateQcReportRequestDto request) {

        QcReport report = findScopedReport(qcReportId);

        if (request.getQcStatus() != null) {
            report.setQcStatus(request.getQcStatus());
        }

        if (request.getDefectNotes() != null) {
            report.setDefectNotes(request.getDefectNotes());
        }

        QcReport savedReport = qcReportRepository.save(report);
        notifyQcUpdate(savedReport, "QC report updated");

        return mapToResponse(savedReport);
    }

    @Override
    public void deleteQcReport(UUID qcReportId) {

        findScopedReport(qcReportId);

        qcReportRepository.deleteById(qcReportId);
    }

    @Override
    public Page<QcReportResponseDto> getQcReports(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort =
                direction.equalsIgnoreCase("desc")
                        ? Sort.by(sortBy).descending()
                        : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(page, size, sort);

        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }
            return qcReportRepository.findByBatch_ManufacturerCompany_CompanyId(companyId, pageable)
                    .map(this::mapToResponse);
        }

        return qcReportRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<QcReportResponseDto> getQcReportsByBatch(
            UUID batchId,
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(page, size);

        findScopedBatch(batchId);

        return qcReportRepository
                .findByBatch_BatchId(
                        batchId,
                        pageable)
                .map(this::mapToResponse);
    }

    private QcReportResponseDto mapToResponse(
            QcReport report) {

        QcReportResponseDto dto =
                new QcReportResponseDto();

        dto.setQcReportId(report.getQcReportId());
        dto.setBatchId(report.getBatch().getBatchId());
        dto.setBatchCode(report.getBatch().getBatchCode());
        dto.setInspectorId(report.getInspector().getUserId());
        dto.setInspectorName(report.getInspector().getFullName());
        dto.setQcStatus(report.getQcStatus());
        dto.setDefectNotes(report.getDefectNotes());

        return dto;
    }

    @Override
    public QcReportResponseDto passQcReport(UUID qcReportId) {

        QcReport report = findScopedReport(qcReportId);

        report.setQcStatus(QcStatus.PASSED);

        QcReport savedReport = qcReportRepository.save(report);
        notifyQcUpdate(savedReport, "QC passed");

        return mapToResponse(savedReport);
    }

    @Override
    public QcReportResponseDto failQcReport(UUID qcReportId) {

        QcReport report = findScopedReport(qcReportId);

        report.setQcStatus(QcStatus.FAILED);

        QcReport savedReport = qcReportRepository.save(report);
        notifyQcUpdate(savedReport, "QC failed");

        return mapToResponse(savedReport);
    }

    @Override
    public QcReportResponseDto retestQcReport(UUID qcReportId) {

        QcReport report = findScopedReport(qcReportId);

        report.setQcStatus(QcStatus.RETEST_REQUIRED);

        QcReport savedReport = qcReportRepository.save(report);
        notifyQcUpdate(savedReport, "QC retest required");

        return mapToResponse(savedReport);
    }

    private ProductionBatch findScopedBatch(UUID batchId) {
        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                throw new ResourceNotFoundException("Batch not found");
            }
            return batchRepository.findByBatchIdAndManufacturerCompany_CompanyId(batchId, companyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));
        }

        return batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));
    }

    private QcReport findScopedReport(UUID qcReportId) {
        if (currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                throw new ResourceNotFoundException("QC Report not found");
            }
            return qcReportRepository.findByQcReportIdAndBatch_ManufacturerCompany_CompanyId(qcReportId, companyId)
                    .orElseThrow(() -> new ResourceNotFoundException("QC Report not found"));
        }

        return qcReportRepository.findById(qcReportId)
                .orElseThrow(() -> new ResourceNotFoundException("QC Report not found"));
    }

    private void notifyQcUpdate(QcReport report, String title) {
        notificationDispatcher.notifyManufacturerRoles(
                report.getBatch().getManufacturerCompany().getCompanyId(),
                List.of("MANUFACTURER", "QUALITY", "PRODUCTION"),
                title,
                "Batch " + report.getBatch().getBatchCode() + " QC status is " + report.getQcStatus() + ".",
                "QUALITY");

        AnalyticsReport analyticsReport = new AnalyticsReport();
        analyticsReport.setCompany(report.getBatch().getManufacturerCompany());
        analyticsReport.setReportType("QC");
        analyticsReport.setMetricValue(
                "Batch " + report.getBatch().getBatchCode() + " is " + report.getQcStatus() + ".");
        analyticsReportRepository.save(analyticsReport);
    }
}
