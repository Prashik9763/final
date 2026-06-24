package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateQuotationRequestDto;
import com.semiconductor.backend.dto.request.UpdateQuotationRequestDto;
import com.semiconductor.backend.dto.response.QuotationResponseDto;
import com.semiconductor.backend.entity.Quotation;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.repository.QuotationRepository;
import com.semiconductor.backend.repository.RfqRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.serviceimpl.QuotationServiceImpl;

@ExtendWith(MockitoExtension.class)
class QuotationServiceImplTest {

    @Mock
    private QuotationRepository quotationRepository;

    @Mock
    private RfqRepository rfqRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private QuotationServiceImpl service;

    @Test
    void createQuotation_ShouldReturnResponse() {

        UUID rfqId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        CreateQuotationRequestDto request =
                new CreateQuotationRequestDto();

        request.setRfqId(rfqId);
        request.setQuotedBy(userId);
        request.setQuotedPrice(
                BigDecimal.valueOf(5000));

        Rfq rfq = new Rfq();
        rfq.setRfqId(rfqId);

        User user = new User();
        user.setUserId(userId);
        user.setFullName("Supplier");

        Quotation quotation =
                new Quotation();

        quotation.setQuotationId(
                UUID.randomUUID());

        quotation.setRfq(rfq);
        quotation.setQuotedBy(user);
        quotation.setQuotedPrice(
                BigDecimal.valueOf(5000));

        quotation.setStatus(
                Status.ACTIVE);

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.of(rfq));

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(quotationRepository.save(
                any(Quotation.class)))
                .thenReturn(quotation);

        QuotationResponseDto response =
                service.createQuotation(request);

        assertNotNull(response);

        assertEquals(
                BigDecimal.valueOf(5000),
                response.getQuotedPrice());
    }

    @Test
    void createQuotation_WhenRfqNotFound_ShouldThrowException() {

        UUID rfqId = UUID.randomUUID();

        CreateQuotationRequestDto request =
                new CreateQuotationRequestDto();

        request.setRfqId(rfqId);

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createQuotation(request));
    }

    @Test
    void getQuotationById_ShouldReturnResponse() {

        UUID quotationId = UUID.randomUUID();

        Rfq rfq = new Rfq();
        rfq.setRfqId(UUID.randomUUID());

        User user = new User();
        user.setUserId(UUID.randomUUID());

        Quotation quotation =
                new Quotation();

        quotation.setQuotationId(
                quotationId);

        quotation.setRfq(rfq);
        quotation.setQuotedBy(user);

        when(quotationRepository.findById(
                quotationId))
                .thenReturn(Optional.of(quotation));

        QuotationResponseDto response =
                service.getQuotationById(
                        quotationId);

        assertNotNull(response);

        assertEquals(
                quotationId,
                response.getQuotationId());
    }

    @Test
    void getQuotationById_WhenNotFound_ShouldThrowException() {

        UUID quotationId = UUID.randomUUID();

        when(quotationRepository.findById(
                quotationId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getQuotationById(
                        quotationId));
    }

    @Test
    void updateQuotation_ShouldUpdateFields() {

        UUID quotationId = UUID.randomUUID();

        Rfq rfq = new Rfq();
        rfq.setRfqId(UUID.randomUUID());

        User user = new User();
        user.setUserId(UUID.randomUUID());

        Quotation quotation =
                new Quotation();

        quotation.setQuotationId(
                quotationId);

        quotation.setRfq(rfq);
        quotation.setQuotedBy(user);

        UpdateQuotationRequestDto request =
                new UpdateQuotationRequestDto();

        request.setRemarks(
                "Updated Remarks");

        when(quotationRepository.findById(
                quotationId))
                .thenReturn(Optional.of(quotation));

        when(quotationRepository.save(
                any(Quotation.class)))
                .thenReturn(quotation);

        QuotationResponseDto response =
                service.updateQuotation(
                        quotationId,
                        request);

        assertEquals(
                "Updated Remarks",
                response.getRemarks());
    }

    @Test
    void deleteQuotation_ShouldSetInactiveStatus() {

        UUID quotationId = UUID.randomUUID();

        Quotation quotation =
                new Quotation();

        quotation.setQuotationId(
                quotationId);

        quotation.setStatus(
                Status.ACTIVE);

        when(quotationRepository.findById(
                quotationId))
                .thenReturn(Optional.of(quotation));

        service.deleteQuotation(
                quotationId);

        assertEquals(
                Status.INACTIVE,
                quotation.getStatus());

        verify(quotationRepository)
                .save(quotation);
    }

    @Test
    void getAllQuotations_ShouldReturnList() {

        Rfq rfq = new Rfq();
        rfq.setRfqId(UUID.randomUUID());

        User user = new User();
        user.setUserId(UUID.randomUUID());

        Quotation quotation =
                new Quotation();

        quotation.setQuotationId(
                UUID.randomUUID());

        quotation.setRfq(rfq);
        quotation.setQuotedBy(user);

        when(quotationRepository.findAll())
                .thenReturn(
                        java.util.List.of(quotation));

        assertEquals(
                1,
                service.getAllQuotations().size());
    }
}