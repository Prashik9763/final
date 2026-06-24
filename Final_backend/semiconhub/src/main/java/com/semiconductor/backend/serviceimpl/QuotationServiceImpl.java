package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateQuotationRequestDto;
import com.semiconductor.backend.dto.request.UpdateQuotationRequestDto;
import com.semiconductor.backend.dto.response.QuotationResponseDto;
import com.semiconductor.backend.entity.Quotation;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.enums.QuotationStatus;
import com.semiconductor.backend.repository.QuotationRepository;
import com.semiconductor.backend.repository.RfqRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.ManufacturerNotificationDispatcher;
import com.semiconductor.backend.service.QuotationService;

@Service
@Transactional
public class QuotationServiceImpl
        implements QuotationService {

    private final QuotationRepository quotationRepository;
    private final RfqRepository rfqRepository;
    private final UserRepository userRepository;
    private final ManufacturerNotificationDispatcher notificationDispatcher;
    private final CurrentUserContextService currentUserContextService;

    public QuotationServiceImpl(
            QuotationRepository quotationRepository,
            RfqRepository rfqRepository,
            UserRepository userRepository,
            ManufacturerNotificationDispatcher notificationDispatcher,
            CurrentUserContextService currentUserContextService) {

        this.quotationRepository = quotationRepository;
        this.rfqRepository = rfqRepository;
        this.userRepository = userRepository;
        this.notificationDispatcher = notificationDispatcher;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public QuotationResponseDto createQuotation(
            CreateQuotationRequestDto request) {

        Rfq rfq =
                rfqRepository.findById(
                        request.getRfqId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "RFQ not found"));

        User user =
                userRepository.findById(
                        request.getQuotedBy())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"));

        Quotation quotation =
                new Quotation();

        quotation.setRfq(rfq);
        quotation.setQuotedBy(user);
        quotation.setQuotationStatus(
                QuotationStatus.DRAFT);
        quotation.setQuotedPrice(request.getQuotedPrice());
        quotation.setEstimatedDelivery(
                request.getEstimatedDelivery());
        quotation.setRemarks(
                request.getRemarks());
        quotation.setStatus(Status.ACTIVE);

        Quotation savedQuotation = quotationRepository.save(quotation);
        notifyQuotation(savedQuotation, "Quotation draft created");

        return mapToResponse(savedQuotation);
    }

    @Override
    public QuotationResponseDto getQuotationById(
            UUID quotationId) {

        return mapToResponse(findScopedQuotationById(quotationId)
                .orElseThrow(() -> new ResourceNotFoundException("Quotation not found")));
    }

    @Override
    public List<QuotationResponseDto>
            getAllQuotations() {

        return getScopedQuotations()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public QuotationResponseDto updateQuotation(
            UUID quotationId,
            UpdateQuotationRequestDto request) {

        Quotation quotation = findScopedQuotationById(quotationId)
                .orElseThrow(() -> new ResourceNotFoundException("Quotation not found"));

        if (request.getQuotedPrice() != null) {
            quotation.setQuotedPrice(
                    request.getQuotedPrice());
        }

        if (request.getEstimatedDelivery() != null) {
            quotation.setEstimatedDelivery(
                    request.getEstimatedDelivery());
        }

        if (request.getRemarks() != null) {
            quotation.setRemarks(
                    request.getRemarks());
        }

        if (request.getStatus() != null) {
            quotation.setStatus(
                    request.getStatus());
        }

        Quotation savedQuotation = quotationRepository.save(quotation);
        notifyQuotation(savedQuotation, "Quotation updated");

        return mapToResponse(savedQuotation);
    }

    @Override
    public void deleteQuotation(
            UUID quotationId) {

        Quotation quotation = findScopedQuotationById(quotationId)
                .orElseThrow(() -> new ResourceNotFoundException("Quotation not found"));

        quotation.setStatus(
                Status.INACTIVE);

        quotationRepository.save(
                quotation);
    }

    @Override
    public Page<QuotationResponseDto> getQuotations(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort =
                direction.equalsIgnoreCase("desc")
                        ? Sort.by(sortBy).descending()
                        : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        sort);

        if (currentUserContextService.isBuyer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }

            return quotationRepository.findByRfq_BuyerCompany_CompanyId(companyId, pageable).map(this::mapToResponse);
        }

        return quotationRepository
                .findAll(pageable)
                .map(this::mapToResponse);
    }

    private QuotationResponseDto mapToResponse(
            Quotation quotation) {

        QuotationResponseDto dto =
                new QuotationResponseDto();

        dto.setQuotationId(
                quotation.getQuotationId());

        dto.setRfqId(
                quotation.getRfq().getRfqId());

        dto.setQuotedBy(
                quotation.getQuotedBy().getUserId());

        dto.setQuotedByName(
                quotation.getQuotedBy().getFullName());

        dto.setQuotedPrice(
                quotation.getQuotedPrice());

        dto.setEstimatedDelivery(
                quotation.getEstimatedDelivery());

        dto.setRemarks(
                quotation.getRemarks());

        // ✅ FIX: correct field mapping
        dto.setStatus(
                quotation.getQuotationStatus());

        return dto;
    }

    @Override
    public QuotationResponseDto submitQuotation(
            UUID quotationId) {

        Quotation quotation = findScopedQuotationById(quotationId)
                .orElseThrow(() -> new ResourceNotFoundException("Quotation not found"));

        quotation.setQuotationStatus(
                QuotationStatus.SUBMITTED);

        Quotation savedQuotation = quotationRepository.save(quotation);
        notifyQuotation(savedQuotation, "Quotation submitted");

        return mapToResponse(savedQuotation);
    }

    @Override
    public QuotationResponseDto approveQuotation(
            UUID quotationId) {

        Quotation quotation = findScopedQuotationById(quotationId)
                .orElseThrow(() -> new ResourceNotFoundException("Quotation not found"));

        quotation.setQuotationStatus(
                QuotationStatus.ACCEPTED);

        Quotation savedQuotation = quotationRepository.save(quotation);
        notifyQuotation(savedQuotation, "Quotation accepted");

        return mapToResponse(savedQuotation);
    }

    @Override
    public QuotationResponseDto rejectQuotation(
            UUID quotationId) {

        Quotation quotation = findScopedQuotationById(quotationId)
                .orElseThrow(() -> new ResourceNotFoundException("Quotation not found"));

        quotation.setQuotationStatus(
                QuotationStatus.REJECTED);

        Quotation savedQuotation = quotationRepository.save(quotation);
        notifyQuotation(savedQuotation, "Quotation rejected");

        return mapToResponse(savedQuotation);
    }

    @Override
    public List<QuotationResponseDto> getQuotationsByRfq(
            UUID rfqId) {

        findScopedRfq(rfqId);

        return quotationRepository
                .findByRfq_RfqId(rfqId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private List<Quotation> getScopedQuotations() {
        if (currentUserContextService.isBuyer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }
            return quotationRepository.findByRfq_BuyerCompany_CompanyId(companyId);
        }
        return quotationRepository.findAll();
    }

    private Optional<Quotation> findScopedQuotationById(UUID quotationId) {
        if (currentUserContextService.isBuyer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Optional.empty();
            }
            return quotationRepository.findByQuotationIdAndRfq_BuyerCompany_CompanyId(quotationId, companyId);
        }
        return quotationRepository.findById(quotationId);
    }

    private Rfq findScopedRfq(UUID rfqId) {
        Rfq rfq = rfqRepository.findById(rfqId)
                .orElseThrow(() -> new ResourceNotFoundException("RFQ not found"));
        if (currentUserContextService.isBuyer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null || rfq.getBuyerCompany() == null || !companyId.equals(rfq.getBuyerCompany().getCompanyId())) {
                throw new ResourceNotFoundException("RFQ not found");
            }
        }
        return rfq;
    }

    private void notifyQuotation(Quotation quotation, String title) {
        notificationDispatcher.notifyManufacturerRoles(
                quotation.getQuotedBy().getCompany().getCompanyId(),
                List.of("MANUFACTURER", "SALES"),
                title,
                "Quotation " + quotation.getQuotationId() + " status is " + quotation.getQuotationStatus() + ".",
                "QUOTATION");
    }
}
