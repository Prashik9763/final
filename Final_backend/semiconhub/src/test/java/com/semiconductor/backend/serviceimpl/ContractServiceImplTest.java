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
import com.semiconductor.backend.dto.request.CreateContractRequestDto;
import com.semiconductor.backend.dto.request.UpdateContractRequestDto;
import com.semiconductor.backend.dto.response.ContractResponseDto;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Contract;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.enums.ContractStatus;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.ContractRepository;
import com.semiconductor.backend.repository.RfqRepository;

@ExtendWith(MockitoExtension.class)
class ContractServiceImplTest {

    @Mock
    private ContractRepository contractRepository;

    @Mock
    private RfqRepository rfqRepository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private ContractServiceImpl service;

    private Contract buildContract() {

        Rfq rfq = new Rfq();
        rfq.setRfqId(UUID.randomUUID());

        Company buyer = new Company();
        buyer.setCompanyId(UUID.randomUUID());
        buyer.setCompanyName("Buyer Company");

        Company supplier = new Company();
        supplier.setCompanyId(UUID.randomUUID());
        supplier.setCompanyName("Supplier Company");

        Contract contract = new Contract();
        contract.setContractId(UUID.randomUUID());
        contract.setRfq(rfq);
        contract.setBuyerCompany(buyer);
        contract.setSupplierCompany(supplier);
        contract.setContractStatus(ContractStatus.DRAFT);

        return contract;
    }

    @Test
    void createContract_ShouldReturnResponse() {

        UUID rfqId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();
        UUID supplierId = UUID.randomUUID();

        CreateContractRequestDto request =
                new CreateContractRequestDto();

        request.setRfqId(rfqId);
        request.setBuyerCompanyId(buyerId);
        request.setSupplierCompanyId(supplierId);
        request.setContractStatus(ContractStatus.DRAFT);

        Rfq rfq = new Rfq();
        rfq.setRfqId(rfqId);

        Company buyer = new Company();
        buyer.setCompanyId(buyerId);
        buyer.setCompanyName("Buyer");

        Company supplier = new Company();
        supplier.setCompanyId(supplierId);
        supplier.setCompanyName("Supplier");

        Contract contract = new Contract();
        contract.setContractId(UUID.randomUUID());
        contract.setRfq(rfq);
        contract.setBuyerCompany(buyer);
        contract.setSupplierCompany(supplier);
        contract.setContractStatus(ContractStatus.DRAFT);

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.of(rfq));

        when(companyRepository.findById(buyerId))
                .thenReturn(Optional.of(buyer));

        when(companyRepository.findById(supplierId))
                .thenReturn(Optional.of(supplier));

        when(contractRepository.save(any(Contract.class)))
                .thenReturn(contract);

        ContractResponseDto response =
                service.createContract(request);

        assertNotNull(response);

        verify(contractRepository)
                .save(any(Contract.class));
    }

    @Test
    void createContract_WhenRfqNotFound_ShouldThrowException() {

        UUID rfqId = UUID.randomUUID();

        CreateContractRequestDto request =
                new CreateContractRequestDto();

        request.setRfqId(rfqId);

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createContract(request));
    }

    @Test
    void createContract_WhenBuyerCompanyNotFound_ShouldThrowException() {

        UUID rfqId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();

        CreateContractRequestDto request =
                new CreateContractRequestDto();

        request.setRfqId(rfqId);
        request.setBuyerCompanyId(buyerId);

        Rfq rfq = new Rfq();

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.of(rfq));

        when(companyRepository.findById(buyerId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createContract(request));
    }

    @Test
    void createContract_WhenSupplierCompanyNotFound_ShouldThrowException() {

        UUID rfqId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();
        UUID supplierId = UUID.randomUUID();

        CreateContractRequestDto request =
                new CreateContractRequestDto();

        request.setRfqId(rfqId);
        request.setBuyerCompanyId(buyerId);
        request.setSupplierCompanyId(supplierId);

        Rfq rfq = new Rfq();

        Company buyer = new Company();

        when(rfqRepository.findById(rfqId))
                .thenReturn(Optional.of(rfq));

        when(companyRepository.findById(buyerId))
                .thenReturn(Optional.of(buyer));

        when(companyRepository.findById(supplierId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createContract(request));
    }

    @Test
    void getContractById_ShouldReturnResponse() {

        UUID contractId = UUID.randomUUID();

        Contract contract = buildContract();
        contract.setContractId(contractId);

        when(contractRepository.findById(contractId))
                .thenReturn(Optional.of(contract));

        ContractResponseDto response =
                service.getContractById(contractId);

        assertNotNull(response);

        assertEquals(
                contractId,
                response.getContractId());
    }

    @Test
    void getContractById_WhenNotFound_ShouldThrowException() {

        UUID contractId = UUID.randomUUID();

        when(contractRepository.findById(contractId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getContractById(contractId));
    }

    @Test
    void updateContract_ShouldUpdateFields() {

        UUID contractId = UUID.randomUUID();

        Contract contract = buildContract();
        contract.setContractId(contractId);

        UpdateContractRequestDto request =
                new UpdateContractRequestDto();

        request.setContractStatus(
                ContractStatus.ACTIVE);

        when(contractRepository.findById(contractId))
                .thenReturn(Optional.of(contract));

        when(contractRepository.save(any(Contract.class)))
                .thenReturn(contract);

        ContractResponseDto response =
                service.updateContract(
                        contractId,
                        request);

        assertNotNull(response);

        assertEquals(
                ContractStatus.ACTIVE,
                response.getContractStatus());
    }

    @Test
    void updateContract_WhenNotFound_ShouldThrowException() {

        UUID contractId = UUID.randomUUID();

        UpdateContractRequestDto request =
                new UpdateContractRequestDto();

        when(contractRepository.findById(contractId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.updateContract(
                        contractId,
                        request));
    }

    @Test
    void approveContract_ShouldUpdateStatus() {

        UUID contractId = UUID.randomUUID();

        Contract contract = buildContract();

        when(contractRepository.findById(contractId))
                .thenReturn(Optional.of(contract));

        when(contractRepository.save(any(Contract.class)))
                .thenReturn(contract);

        ContractResponseDto response =
                service.approveContract(contractId);

        assertNotNull(response);

        assertEquals(
                ContractStatus.ACTIVE,
                response.getContractStatus());

        verify(contractRepository)
                .save(any(Contract.class));
    }

    @Test
    void approveContract_WhenNotFound_ShouldThrowException() {

        UUID contractId = UUID.randomUUID();

        when(contractRepository.findById(contractId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.approveContract(contractId));
    }

    @Test
    void completeContract_ShouldUpdateStatus() {

        UUID contractId = UUID.randomUUID();

        Contract contract = buildContract();

        when(contractRepository.findById(contractId))
                .thenReturn(Optional.of(contract));

        when(contractRepository.save(any(Contract.class)))
                .thenReturn(contract);

        ContractResponseDto response =
                service.completeContract(contractId);

        assertNotNull(response);

        assertEquals(
                ContractStatus.COMPLETED,
                response.getContractStatus());

        verify(contractRepository)
                .save(any(Contract.class));
    }

    @Test
    void completeContract_WhenNotFound_ShouldThrowException() {

        UUID contractId = UUID.randomUUID();

        when(contractRepository.findById(contractId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.completeContract(contractId));
    }

    @Test
    void terminateContract_ShouldUpdateStatus() {

        UUID contractId = UUID.randomUUID();

        Contract contract = buildContract();

        when(contractRepository.findById(contractId))
                .thenReturn(Optional.of(contract));

        when(contractRepository.save(any(Contract.class)))
                .thenReturn(contract);

        ContractResponseDto response =
                service.terminateContract(contractId);

        assertNotNull(response);

        assertEquals(
                ContractStatus.TERMINATED,
                response.getContractStatus());

        verify(contractRepository)
                .save(any(Contract.class));
    }

    @Test
    void terminateContract_WhenNotFound_ShouldThrowException() {

        UUID contractId = UUID.randomUUID();

        when(contractRepository.findById(contractId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.terminateContract(contractId));
    }

    @Test
    void deleteContract_ShouldCallRepository() {

        UUID contractId = UUID.randomUUID();

        when(contractRepository.existsById(contractId))
                .thenReturn(true);

        service.deleteContract(contractId);

        verify(contractRepository)
                .deleteById(contractId);
    }
    
    @Test
    void deleteContract_WhenNotFound_ShouldThrowException() {

        UUID contractId = UUID.randomUUID();

        when(contractRepository.existsById(contractId))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteContract(contractId));
    }
}