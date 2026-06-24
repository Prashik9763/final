package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateAnalyticsReportRequestDto;
import com.semiconductor.backend.dto.request.UpdateAnalyticsReportRequestDto;
import com.semiconductor.backend.dto.response.AnalyticsReportResponseDto;
import com.semiconductor.backend.entity.AnalyticsReport;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.repository.AnalyticsReportRepository;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.service.AnalyticsReportService;

@Service
@Transactional
public class AnalyticsReportServiceImpl implements AnalyticsReportService {

    private final AnalyticsReportRepository repository;
    private final CompanyRepository companyRepository;
    private final CurrentUserContextService currentUserContextService;

    public AnalyticsReportServiceImpl(
            AnalyticsReportRepository repository,
            CompanyRepository companyRepository,
            CurrentUserContextService currentUserContextService) {

        this.repository = repository;
        this.companyRepository = companyRepository;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public AnalyticsReportResponseDto createAnalyticsReport(CreateAnalyticsReportRequestDto request) {
        Company company = resolveCompanyForCurrentUser(request.getCompanyId());

        AnalyticsReport report = new AnalyticsReport();
        report.setCompany(company);
        report.setReportType(request.getReportType());
        report.setMetricValue(request.getMetricValue());

        return mapToResponse(repository.save(report));
    }

    @Override
    public AnalyticsReportResponseDto getAnalyticsReportById(UUID analyticsId) {
        return mapToResponse(findScopedReportById(analyticsId)
                .orElseThrow(() -> new ResourceNotFoundException("Analytics report not found")));
    }

    @Override
    public List<AnalyticsReportResponseDto> getAllAnalyticsReports() {
        return getScopedReports().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public AnalyticsReportResponseDto updateAnalyticsReport(UUID analyticsId, UpdateAnalyticsReportRequestDto request) {
        AnalyticsReport report = findScopedReportById(analyticsId)
                .orElseThrow(() -> new ResourceNotFoundException("Analytics report not found"));

        if (request.getReportType() != null) {
            report.setReportType(request.getReportType());
        }
        if (request.getMetricValue() != null) {
            report.setMetricValue(request.getMetricValue());
        }

        return mapToResponse(repository.save(report));
    }

    @Override
    public void deleteAnalyticsReport(UUID analyticsId) {
        AnalyticsReport report = findScopedReportById(analyticsId)
                .orElseThrow(() -> new ResourceNotFoundException("Analytics report not found"));
        report.setIsDeleted(true);
        repository.save(report);
    }

    @Override
    public List<AnalyticsReportResponseDto> getReportsByCompany(UUID companyId) {
        if (isCompanyScopedUser()) {
            companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }
        }

        return repository.findByCompanyCompanyIdAndIsDeletedFalseOrderByGeneratedAtDesc(companyId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AnalyticsReportResponseDto> getPagedReports(Pageable pageable) {
        if (isCompanyScopedUser()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }
            return repository.findByCompanyCompanyIdAndIsDeletedFalse(companyId, pageable).map(this::mapToResponse);
        }

        return repository.findByIsDeletedFalse(pageable).map(this::mapToResponse);
    }

    private Company resolveCompanyForCurrentUser(UUID requestedCompanyId) {
        if (isCompanyScopedUser()) {
            UUID currentCompanyId = currentUserContextService.getCurrentCompanyId();
            if (currentCompanyId == null) {
                throw new ResourceNotFoundException("Company not found");
            }

            return companyRepository.findById(currentCompanyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        }

        return companyRepository.findById(requestedCompanyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
    }

    private Optional<AnalyticsReport> findScopedReportById(UUID analyticsId) {
        if (isCompanyScopedUser()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Optional.empty();
            }
            return repository.findByAnalyticsIdAndCompany_CompanyIdAndIsDeletedFalse(analyticsId, companyId);
        }

        return repository.findByAnalyticsIdAndIsDeletedFalse(analyticsId);
    }

    private List<AnalyticsReport> getScopedReports() {
        if (isCompanyScopedUser()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }
            return repository.findByCompanyCompanyIdAndIsDeletedFalseOrderByGeneratedAtDesc(companyId);
        }

        return repository.findByIsDeletedFalseOrderByGeneratedAtDesc();
    }

    private boolean isCompanyScopedUser() {
        return currentUserContextService.isDistributor()
                || currentUserContextService.isDesignHouse()
                || currentUserContextService.isManufacturer();
    }

    private AnalyticsReportResponseDto mapToResponse(AnalyticsReport report) {
        AnalyticsReportResponseDto dto = new AnalyticsReportResponseDto();
        dto.setAnalyticsId(report.getAnalyticsId());
        dto.setCompanyId(report.getCompany().getCompanyId());
        dto.setCompanyName(report.getCompany().getCompanyName());
        dto.setReportType(report.getReportType());
        dto.setMetricValue(report.getMetricValue());
        dto.setGeneratedAt(report.getGeneratedAt());
        return dto;
    }
}
