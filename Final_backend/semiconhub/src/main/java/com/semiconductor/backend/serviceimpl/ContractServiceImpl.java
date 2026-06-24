package com.semiconductor.backend.serviceimpl;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateContractRequestDto;
import com.semiconductor.backend.dto.request.UpdateContractRequestDto;
import com.semiconductor.backend.dto.response.ContractResponseDto;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Contract;
import com.semiconductor.backend.entity.Document;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.enums.ContractStatus;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.ContractRepository;
import com.semiconductor.backend.repository.DocumentRepository;
import com.semiconductor.backend.repository.RfqRepository;
import com.semiconductor.backend.service.ContractService;
import com.semiconductor.backend.service.ManufacturerNotificationDispatcher;

@Service
@Transactional
public class ContractServiceImpl implements ContractService {

    private final ContractRepository contractRepository;
    private final RfqRepository rfqRepository;
    private final CompanyRepository companyRepository;
    private final DocumentRepository documentRepository;
    private final ManufacturerNotificationDispatcher notificationDispatcher;
    private final CurrentUserContextService currentUserContextService;

    public ContractServiceImpl(
            ContractRepository contractRepository,
            RfqRepository rfqRepository,
            CompanyRepository companyRepository,
            DocumentRepository documentRepository,
            ManufacturerNotificationDispatcher notificationDispatcher,
            CurrentUserContextService currentUserContextService) {
        this.contractRepository = contractRepository;
        this.rfqRepository = rfqRepository;
        this.companyRepository = companyRepository;
        this.documentRepository = documentRepository;
        this.notificationDispatcher = notificationDispatcher;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public ContractResponseDto createContract(CreateContractRequestDto request) {
        Company buyer = companyRepository.findById(request.getBuyerCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Buyer company not found"));

        Company supplier = companyRepository.findById(request.getSupplierCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier company not found"));

        boolean supplierIsManufacturer = isCompanyType(supplier, "MANUFACTURER");
        boolean supplierIsDesign = isCompanyType(supplier, "DESIGN", "DESIGN_HOUSE");

        if (supplierIsManufacturer && request.getRfqId() == null) {
            throw new BadRequestException("RFQ is required for manufacturer contracts");
        }

        if (supplierIsDesign && request.getRfqId() != null) {
            throw new BadRequestException("RFQ is not required for design contracts");
        }

        Rfq rfq = null;
        if (request.getRfqId() != null) {
            rfq = rfqRepository.findById(request.getRfqId())
                    .orElseThrow(() -> new ResourceNotFoundException("RFQ not found"));

            if (rfq.getBuyerCompany() == null || !buyer.getCompanyId().equals(rfq.getBuyerCompany().getCompanyId())) {
                throw new BadRequestException("RFQ does not belong to the selected buyer company");
            }

            if (rfq.getSupplierCompany() == null || !supplier.getCompanyId().equals(rfq.getSupplierCompany().getCompanyId())) {
                throw new BadRequestException("RFQ does not match the selected supplier company");
            }
        }

        Contract contract = new Contract();
        contract.setRfq(rfq);
        contract.setBuyerCompany(buyer);
        contract.setSupplierCompany(supplier);
        contract.setContractStatus(ContractStatus.DRAFT);
        if (request.getContractStatus() != null) {
            contract.setContractStatus(request.getContractStatus());
        }
        contract.setStartDate(request.getStartDate());
        contract.setEndDate(request.getEndDate());

        Contract saved = contractRepository.save(contract);
        notifyParties(saved, buyer, supplier, rfq);
        return mapToResponse(saved);
    }

    @Override
    public ContractResponseDto getContractById(UUID contractId) {
        return mapToResponse(findScopedContractById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found")));
    }

    @Override
    public List<ContractResponseDto> getAllContracts() {
        return getScopedContracts().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public ContractResponseDto updateContract(UUID contractId, UpdateContractRequestDto request) {
        Contract contract = findScopedContractById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found"));

        if (request.getContractStatus() != null) {
            contract.setContractStatus(request.getContractStatus());
        }
        if (request.getStartDate() != null) {
            contract.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            contract.setEndDate(request.getEndDate());
        }

        return mapToResponse(contractRepository.save(contract));
    }

    @Override
    public void deleteContract(UUID contractId) {
        if (findScopedContractById(contractId).isEmpty()) {
            throw new ResourceNotFoundException("Contract not found");
        }
        contractRepository.deleteById(contractId);
    }

    @Override
    public Page<ContractResponseDto> getContracts(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        UUID companyId = currentUserContextService.getCurrentCompanyId();

        if (companyId != null) {
            if (currentUserContextService.isBuyer()) {
                return contractRepository.findByBuyerCompany_CompanyId(companyId, pageable).map(this::mapToResponse);
            }
            if (currentUserContextService.isDesignHouse() || currentUserContextService.isManufacturer()) {
                return contractRepository.findBySupplierCompany_CompanyId(companyId, pageable).map(this::mapToResponse);
            }
        }

        return contractRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    public ContractResponseDto approveContract(UUID contractId) {
        Contract contract = findScopedContractById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found"));

        contract.setContractStatus(ContractStatus.ACTIVE);
        Contract saved = contractRepository.save(contract);
        notifyLifecycle(saved, "Contract approved", "has been approved and is now active.");
        return mapToResponse(saved);
    }

    @Override
    public ContractResponseDto completeContract(UUID contractId) {
        Contract contract = findScopedContractById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found"));

        contract.setContractStatus(ContractStatus.COMPLETED);
        Contract saved = contractRepository.save(contract);
        notifyLifecycle(saved, "Contract completed", "has been completed successfully.");
        return mapToResponse(saved);
    }

    @Override
    public ContractResponseDto terminateContract(UUID contractId) {
        Contract contract = findScopedContractById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found"));

        contract.setContractStatus(ContractStatus.TERMINATED);
        Contract saved = contractRepository.save(contract);
        notifyLifecycle(saved, "Contract terminated", "has been terminated.");
        return mapToResponse(saved);
    }

    @Override
    public List<ContractResponseDto> getContractsByRfq(UUID rfqId) {
        findScopedRfq(rfqId);
        return contractRepository.findByRfq_RfqId(rfqId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private ContractResponseDto mapToResponse(Contract contract) {
        ContractResponseDto dto = new ContractResponseDto();
        dto.setContractId(contract.getContractId());
        dto.setRfqId(contract.getRfq() != null ? contract.getRfq().getRfqId() : null);
        dto.setBuyerCompanyId(contract.getBuyerCompany().getCompanyId());
        dto.setBuyerCompanyName(contract.getBuyerCompany().getCompanyName());
        dto.setSupplierCompanyId(contract.getSupplierCompany().getCompanyId());
        dto.setSupplierCompanyName(contract.getSupplierCompany().getCompanyName());
        dto.setContractStatus(contract.getContractStatus());
        dto.setStartDate(contract.getStartDate());
        dto.setEndDate(contract.getEndDate());
        dto.setContractDocument(findLatestContractDocumentName(contract.getContractId()));
        return dto;
    }

    private String findLatestContractDocumentName(UUID contractId) {
        return documentRepository.findByEntityTypeAndEntityId("CONTRACT", contractId).stream()
                .filter(document -> document.getDocumentName() != null)
                .max(Comparator.comparing(Document::getUploadedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(Document::getDocumentName)
                .orElse(null);
    }

    private List<Contract> getScopedContracts() {
        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return contractRepository.findAll();
        }
        if (currentUserContextService.isBuyer()) {
            return contractRepository.findByBuyerCompany_CompanyId(companyId);
        }
        if (currentUserContextService.isDesignHouse() || currentUserContextService.isManufacturer()) {
            return contractRepository.findBySupplierCompany_CompanyId(companyId);
        }
        return contractRepository.findAll();
    }

    private Optional<Contract> findScopedContractById(UUID contractId) {
        UUID companyId = currentUserContextService.getCurrentCompanyId();
        if (companyId == null) {
            return contractRepository.findById(contractId);
        }
        if (currentUserContextService.isBuyer()) {
            return contractRepository.findByContractIdAndBuyerCompany_CompanyId(contractId, companyId);
        }
        if (currentUserContextService.isDesignHouse() || currentUserContextService.isManufacturer()) {
            return contractRepository.findByContractIdAndSupplierCompany_CompanyId(contractId, companyId);
        }
        return contractRepository.findById(contractId);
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
        if (currentUserContextService.isDesignHouse() || currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null || rfq.getSupplierCompany() == null || !companyId.equals(rfq.getSupplierCompany().getCompanyId())) {
                throw new ResourceNotFoundException("RFQ not found");
            }
        }
        return rfq;
    }

    private void notifyParties(Contract contract, Company buyer, Company supplier, Rfq rfq) {
        String title = "Contract created";
        String description = buildContractDescription(contract, rfq, supplier);
        notificationDispatcher.notifyCompanyUsers(buyer.getCompanyId(), title, description, "CONTRACT");
        notificationDispatcher.notifyCompanyUsers(supplier.getCompanyId(), title, description, "CONTRACT");
    }

    private void notifyLifecycle(Contract contract, String title, String action) {
        String description = "Contract " + contract.getContractId() + " " + action;
        notificationDispatcher.notifyCompanyUsers(contract.getBuyerCompany().getCompanyId(), title, description, "CONTRACT");
        notificationDispatcher.notifyCompanyUsers(contract.getSupplierCompany().getCompanyId(), title, description, "CONTRACT");
    }

    private String buildContractDescription(Contract contract, Rfq rfq, Company supplier) {
        String supplierType = supplier.getCompanyType() != null ? supplier.getCompanyType().name() : "SUPPLIER";
        StringBuilder builder = new StringBuilder();
        builder.append("Contract ").append(contract.getContractId()).append(" was created for ").append(supplierType.toLowerCase()).append(" ").append(supplier.getCompanyName()).append(".");
        if (rfq != null) {
            builder.append(" Linked RFQ: ").append(rfq.getRfqId()).append('.');
        }
        return builder.toString();
    }

    private boolean isCompanyType(Company company, String... values) {
        if (company == null || company.getCompanyType() == null) {
            return false;
        }
        String normalized = company.getCompanyType().name().trim().toUpperCase();
        for (String value : values) {
            if (StringUtils.hasText(value) && normalized.equals(value.toUpperCase())) {
                return true;
            }
        }
        return false;
    }
}
