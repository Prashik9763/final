package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateRfqRequestDto;
import com.semiconductor.backend.dto.request.UpdateRfqRequestDto;
import com.semiconductor.backend.dto.response.RfqResponseDto;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.enums.RfqStatus;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.RequirementRepository;
import com.semiconductor.backend.repository.RfqRepository;

@ExtendWith(MockitoExtension.class)
class RfqServiceImplTest {

    @Mock
    private RfqRepository rfqRepository;

    @Mock
    private RequirementRepository requirementRepository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private RfqServiceImpl service;

    @Test
    void createRfq_ShouldReturnResponse() {

        UUID requirementId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();
        UUID supplierId = UUID.randomUUID();

        CreateRfqRequestDto request =
                new CreateRfqRequestDto();

        request.setRequirementId(requirementId);
        request.setBuyerCompanyId(buyerId);
        request.setSupplierCompanyId(supplierId);
        request.setRfqType("BULK");
        request.setPriority("HIGH");

        Requirement requirement =
                new Requirement();

        requirement.setRequirementId(
                requirementId);

        requirement.setTitle(
                "Processor Requirement");

        Company buyer =
                new Company();

        buyer.setCompanyId(buyerId);
        buyer.setCompanyName("Intel");

        Company supplier =
                new Company();

        supplier.setCompanyId(supplierId);
        supplier.setCompanyName("AMD");

        Rfq rfq =
                buildRfq();

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.of(requirement));

        when(companyRepository.findById(
                buyerId))
                .thenReturn(Optional.of(buyer));

        when(companyRepository.findById(
                supplierId))
                .thenReturn(Optional.of(supplier));

        when(rfqRepository.save(
                any(Rfq.class)))
                .thenReturn(rfq);

        RfqResponseDto response =
                service.createRfq(request);

        assertNotNull(response);

        verify(rfqRepository)
                .save(any(Rfq.class));
    }

    @Test
    void createRfq_WhenRequirementNotFound_ShouldThrowException() {

        UUID requirementId =
                UUID.randomUUID();

        CreateRfqRequestDto request =
                new CreateRfqRequestDto();

        request.setRequirementId(
                requirementId);

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createRfq(request));
    }

    @Test
    void createRfq_WhenBuyerNotFound_ShouldThrowException() {

        UUID requirementId =
                UUID.randomUUID();

        UUID buyerId =
                UUID.randomUUID();

        CreateRfqRequestDto request =
                new CreateRfqRequestDto();

        request.setRequirementId(
                requirementId);

        request.setBuyerCompanyId(
                buyerId);

        Requirement requirement =
                new Requirement();

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.of(requirement));

        when(companyRepository.findById(
                buyerId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createRfq(request));
    }

    @Test
    void createRfq_WhenSupplierNotFound_ShouldThrowException() {

        UUID requirementId =
                UUID.randomUUID();

        UUID buyerId =
                UUID.randomUUID();

        UUID supplierId =
                UUID.randomUUID();

        CreateRfqRequestDto request =
                new CreateRfqRequestDto();

        request.setRequirementId(
                requirementId);

        request.setBuyerCompanyId(
                buyerId);

        request.setSupplierCompanyId(
                supplierId);

        Requirement requirement =
                new Requirement();

        Company buyer =
                new Company();

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.of(requirement));

        when(companyRepository.findById(
                buyerId))
                .thenReturn(Optional.of(buyer));

        when(companyRepository.findById(
                supplierId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createRfq(request));
    }

    @Test
    void getRfqById_ShouldReturnResponse() {

        UUID rfqId =
                UUID.randomUUID();

        Rfq rfq =
                buildRfq();

        rfq.setRfqId(rfqId);

        when(rfqRepository.findById(
                rfqId))
                .thenReturn(Optional.of(rfq));

        RfqResponseDto response =
                service.getRfqById(rfqId);

        assertNotNull(response);

        assertEquals(
                rfqId,
                response.getRfqId());
    }

    @Test
    void getRfqById_WhenNotFound_ShouldThrowException() {

        UUID rfqId =
                UUID.randomUUID();

        when(rfqRepository.findById(
                rfqId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getRfqById(rfqId));
    }

    @Test
    void getAllRfqs_ShouldReturnList() {

        when(rfqRepository.findAll())
                .thenReturn(List.of(buildRfq()));

        List<RfqResponseDto> response =
                service.getAllRfqs();

        assertEquals(
                1,
                response.size());
    }

    @Test
    void updateRfq_ShouldUpdateFields() {

        UUID rfqId =
                UUID.randomUUID();

        Rfq rfq =
                buildRfq();

        UpdateRfqRequestDto request =
                new UpdateRfqRequestDto();

        request.setRfqType("UPDATED");
        request.setPriority("LOW");
        request.setStatus(
                RfqStatus.SUBMITTED);

        when(rfqRepository.findById(
                rfqId))
                .thenReturn(Optional.of(rfq));

        when(rfqRepository.save(
                any(Rfq.class)))
                .thenReturn(rfq);

        RfqResponseDto response =
                service.updateRfq(
                        rfqId,
                        request);

        assertNotNull(response);

        verify(rfqRepository)
                .save(any(Rfq.class));
    }

    @Test
    void updateRfq_WhenNotFound_ShouldThrowException() {

        UUID rfqId =
                UUID.randomUUID();

        when(rfqRepository.findById(
                rfqId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.updateRfq(
                        rfqId,
                        new UpdateRfqRequestDto()));
    }

    @Test
    void deleteRfq_ShouldCancelRfq() {

        UUID rfqId =
                UUID.randomUUID();

        Rfq rfq =
                buildRfq();

        when(rfqRepository.findById(
                rfqId))
                .thenReturn(Optional.of(rfq));

        service.deleteRfq(rfqId);

        verify(rfqRepository)
                .save(rfq);
    }

    @Test
    void deleteRfq_WhenNotFound_ShouldThrowException() {

        UUID rfqId =
                UUID.randomUUID();

        when(rfqRepository.findById(
                rfqId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteRfq(rfqId));
    }
    
    
    @Test
    void submitRfq_ShouldSubmitRfq() {

        UUID rfqId = UUID.randomUUID();

        Rfq rfq = buildRfq();
        rfq.setStatus(RfqStatus.DRAFT);

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.of(rfq));

        when(rfqRepository.save(any(Rfq.class)))
                .thenReturn(rfq);

        RfqResponseDto response =
                service.submitRfq(rfqId);

        assertNotNull(response);

        verify(rfqRepository)
                .save(any(Rfq.class));
    }

    @Test
    void submitRfq_WhenNotFound_ShouldThrowException() {

        UUID rfqId = UUID.randomUUID();

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.submitRfq(rfqId));
    }

    @Test
    void submitRfq_WhenCancelled_ShouldThrowException() {

        UUID rfqId = UUID.randomUUID();

        Rfq rfq = buildRfq();
        rfq.setStatus(RfqStatus.CANCELLED);

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.of(rfq));

        assertThrows(
                com.semiconductor.backend.common.exception.BadRequestException.class,
                () -> service.submitRfq(rfqId));
    }

    @Test
    void cancelRfq_ShouldCancelRfq() {

        UUID rfqId = UUID.randomUUID();

        Rfq rfq = buildRfq();
        rfq.setStatus(RfqStatus.DRAFT);

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.of(rfq));

        when(rfqRepository.save(any(Rfq.class)))
                .thenReturn(rfq);

        RfqResponseDto response =
                service.cancelRfq(rfqId);

        assertNotNull(response);

        verify(rfqRepository)
                .save(any(Rfq.class));
    }

    @Test
    void cancelRfq_WhenNotFound_ShouldThrowException() {

        UUID rfqId = UUID.randomUUID();

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.cancelRfq(rfqId));
    }

    @Test
    void cancelRfq_WhenApproved_ShouldThrowException() {

        UUID rfqId = UUID.randomUUID();

        Rfq rfq = buildRfq();
        rfq.setStatus(RfqStatus.APPROVED);

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.of(rfq));

        assertThrows(
                com.semiconductor.backend.common.exception.BadRequestException.class,
                () -> service.cancelRfq(rfqId));
    }

    @Test
    void getRfqStatus_ShouldReturnStatus() {

        UUID rfqId = UUID.randomUUID();

        Rfq rfq = buildRfq();
        rfq.setStatus(RfqStatus.SUBMITTED);

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.of(rfq));

        String status =
                service.getRfqStatus(rfqId);

        assertEquals(
                "SUBMITTED",
                status);
    }

    @Test
    void getRfqStatus_WhenNotFound_ShouldThrowException() {

        UUID rfqId = UUID.randomUUID();

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getRfqStatus(rfqId));
    }

    @Test
    void getRfqHistory_ShouldReturnFilteredRfqs() {

        Rfq approved = buildRfq();
        approved.setStatus(RfqStatus.APPROVED);

        Rfq rejected = buildRfq();
        rejected.setStatus(RfqStatus.REJECTED);

        when(rfqRepository.findAll())
                .thenReturn(List.of(
                        approved,
                        rejected));

        List<RfqResponseDto> response =
                service.getRfqHistory();

        assertEquals(
                2,
                response.size());
    }

    @Test
    void searchRfqs_WithKeyword_ShouldReturnResults() {

        when(rfqRepository
                .findByRfqTypeContainingIgnoreCase(
                        "BULK"))
                .thenReturn(
                        List.of(buildRfq()));

        List<RfqResponseDto> response =
                service.searchRfqs(
                        "BULK",
                        null);

        assertEquals(
                1,
                response.size());
    }

    @Test
    void searchRfqs_WithStatus_ShouldReturnResults() {

        when(rfqRepository.findByStatus(
                RfqStatus.DRAFT))
                .thenReturn(
                        List.of(buildRfq()));

        List<RfqResponseDto> response =
                service.searchRfqs(
                        null,
                        "DRAFT");

        assertEquals(
                1,
                response.size());
    }

    @Test
    void searchRfqs_WithKeywordAndStatus_ShouldReturnResults() {

        when(rfqRepository
                .findByStatusAndRfqTypeContainingIgnoreCase(
                        eq(RfqStatus.DRAFT),
                        eq("BULK")))
                .thenReturn(
                        List.of(buildRfq()));

        List<RfqResponseDto> response =
                service.searchRfqs(
                        "BULK",
                        "DRAFT");

        assertEquals(
                1,
                response.size());
    }

    @Test
    void searchRfqs_WhenInvalidStatus_ShouldThrowException() {

        assertThrows(
                com.semiconductor.backend.common.exception.BadRequestException.class,
                () -> service.searchRfqs(
                        "BULK",
                        "INVALID"));
    }

    @Test
    void getRfqResponses_ShouldReturnMessage() {

        UUID rfqId = UUID.randomUUID();

        when(rfqRepository.findById(rfqId))
                .thenReturn(
                        Optional.of(buildRfq()));

        Object response =
                service.getRfqResponses(
                        rfqId);

        assertNotNull(response);
    }

    @Test
    void getRfqResponses_WhenNotFound_ShouldThrowException() {

        UUID rfqId = UUID.randomUUID();

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getRfqResponses(
                        rfqId));
    }

    private Rfq buildRfq() {

        Requirement requirement =
                new Requirement();

        requirement.setRequirementId(
                UUID.randomUUID());

        requirement.setTitle(
                "Processor Requirement");

        Company buyer =
                new Company();

        buyer.setCompanyId(
                UUID.randomUUID());

        buyer.setCompanyName(
                "Intel");

        Company supplier =
                new Company();

        supplier.setCompanyId(
                UUID.randomUUID());

        supplier.setCompanyName(
                "AMD");

        Rfq rfq =
                new Rfq();

        rfq.setRfqId(
                UUID.randomUUID());

        rfq.setRequirement(
                requirement);

        rfq.setBuyerCompany(
                buyer);

        rfq.setSupplierCompany(
                supplier);

        rfq.setRfqType(
                "BULK");

        rfq.setPriority(
                "HIGH");

        rfq.setStatus(
                RfqStatus.DRAFT);

        return rfq;
    }
}