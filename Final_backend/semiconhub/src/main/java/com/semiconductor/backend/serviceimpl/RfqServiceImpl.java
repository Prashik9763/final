package com.semiconductor.backend.serviceimpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateRfqRequestDto;
import com.semiconductor.backend.dto.response.RfqResponseDto;
import com.semiconductor.backend.dto.request.UpdateRfqRequestDto;
import com.semiconductor.backend.entity.FeasibilityAnalysis;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.RfqStatus;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.FeasibilityAnalysisRepository;
import com.semiconductor.backend.repository.RequirementRepository;
import com.semiconductor.backend.repository.RfqRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.ManufacturerNotificationDispatcher;
import com.semiconductor.backend.service.RfqService;

@Service
@Transactional
public class RfqServiceImpl implements RfqService {

    private final RfqRepository rfqRepository;
    private final RequirementRepository requirementRepository;
    private final CompanyRepository companyRepository;
    private final FeasibilityAnalysisRepository feasibilityAnalysisRepository;
    private final UserRepository userRepository;
    private final ManufacturerNotificationDispatcher notificationDispatcher;
    private final CurrentUserContextService currentUserContextService;

    public RfqServiceImpl(
            RfqRepository rfqRepository,
            RequirementRepository requirementRepository,
            CompanyRepository companyRepository,
            FeasibilityAnalysisRepository feasibilityAnalysisRepository,
            UserRepository userRepository,
            ManufacturerNotificationDispatcher notificationDispatcher,
            CurrentUserContextService currentUserContextService) {

        this.rfqRepository = rfqRepository;
        this.requirementRepository = requirementRepository;
        this.companyRepository = companyRepository;
        this.feasibilityAnalysisRepository = feasibilityAnalysisRepository;
        this.userRepository = userRepository;
        this.notificationDispatcher = notificationDispatcher;
        this.currentUserContextService = currentUserContextService;
    }

    @Override
    public RfqResponseDto createRfq(CreateRfqRequestDto request) {
        Requirement requirement = requirementRepository.findById(request.getRequirementId())
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found"));

        Company buyer = companyRepository.findById(request.getBuyerCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Buyer company not found"));

        Company supplier = companyRepository.findById(request.getSupplierCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier company not found"));

        Rfq rfq = new Rfq();
        rfq.setRequirement(requirement);
        rfq.setBuyerCompany(buyer);
        rfq.setSupplierCompany(supplier);
        rfq.setRfqType(request.getRfqType());
        rfq.setPriority(request.getPriority());
        rfq.setStatus(RfqStatus.DRAFT);

        Rfq savedRfq = rfqRepository.save(rfq);
        notifySales(savedRfq, "New RFQ received",
                "RFQ " + savedRfq.getRfqId() + " was created by " + buyer.getCompanyName() + ".");
        return mapToResponse(savedRfq);
    }

    @Override
    public RfqResponseDto getRfqById(UUID rfqId) {
        return mapToResponse(findScopedRfqById(rfqId)
                .orElseThrow(() -> new ResourceNotFoundException("RFQ not found")));
    }

    @Override
    public List<RfqResponseDto> getAllRfqs() {
        return getScopedRfqs().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public RfqResponseDto updateRfq(UUID rfqId, UpdateRfqRequestDto request) {
        Rfq rfq = findScopedRfqById(rfqId)
                .orElseThrow(() -> new ResourceNotFoundException("RFQ not found"));

        if (request.getRequirementId() != null) {
            Requirement requirement = requirementRepository.findById(request.getRequirementId())
                    .orElseThrow(() -> new ResourceNotFoundException("Requirement not found"));
            rfq.setRequirement(requirement);
        }
        if (request.getRfqType() != null) {
            rfq.setRfqType(request.getRfqType());
        }
        if (request.getPriority() != null) {
            rfq.setPriority(request.getPriority());
        }
        if (request.getStatus() != null) {
            rfq.setStatus(request.getStatus());
        }

        Rfq savedRfq = rfqRepository.save(rfq);
        notifySales(savedRfq, "RFQ updated",
                "RFQ " + savedRfq.getRfqId() + " status is " + savedRfq.getStatus() + ".");
        if (savedRfq.getStatus() == RfqStatus.APPROVED) {
            createFeasibilityIfMissing(savedRfq);
        }
        return mapToResponse(savedRfq);
    }

    @Override
    public void deleteRfq(UUID rfqId) {
        Rfq rfq = findScopedRfqById(rfqId)
                .orElseThrow(() -> new ResourceNotFoundException("RFQ not found"));

        rfq.setStatus(RfqStatus.CANCELLED);
        rfqRepository.save(rfq);
    }

    @Override
    public Page<RfqResponseDto> getRfqs(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        if (currentUserContextService.isDistributor() || currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }

            return rfqRepository.findBySupplierCompany_CompanyId(companyId, pageable).map(this::mapToResponse);
        }

        if (currentUserContextService.isBuyer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Page.empty(pageable);
            }

            return rfqRepository.findByBuyerCompany_CompanyId(companyId, pageable).map(this::mapToResponse);
        }

        return Page.empty(pageable);
    }

    @Override
    public RfqResponseDto submitRfq(UUID rfqId) {
        Rfq rfq = findScopedRfqById(rfqId)
                .orElseThrow(() -> new ResourceNotFoundException("RFQ not found"));

        if (rfq.getStatus() == RfqStatus.CANCELLED || rfq.getStatus() == RfqStatus.SUBMITTED) {
            throw new BadRequestException("RFQ cannot be submitted");
        }

        rfq.setStatus(RfqStatus.SUBMITTED);
        Rfq savedRfq = rfqRepository.save(rfq);
        notifySales(savedRfq, "RFQ submitted",
                "RFQ " + savedRfq.getRfqId() + " is submitted and ready for quotation review.");
        return mapToResponse(savedRfq);
    }

    @Override
    public RfqResponseDto cancelRfq(UUID rfqId) {
        Rfq rfq = findScopedRfqById(rfqId)
                .orElseThrow(() -> new ResourceNotFoundException("RFQ not found"));

        if (rfq.getStatus() == RfqStatus.APPROVED || rfq.getStatus() == RfqStatus.CANCELLED) {
            throw new BadRequestException("RFQ cannot be cancelled");
        }

        rfq.setStatus(RfqStatus.CANCELLED);
        Rfq savedRfq = rfqRepository.save(rfq);
        notifySales(savedRfq, "RFQ cancelled", "RFQ " + savedRfq.getRfqId() + " was cancelled.");
        return mapToResponse(savedRfq);
    }

    @Override
    public String getRfqStatus(UUID rfqId) {
        Rfq rfq = findScopedRfqById(rfqId)
                .orElseThrow(() -> new ResourceNotFoundException("RFQ not found"));
        return rfq.getStatus().name();
    }

    @Override
    public List<RfqResponseDto> getRfqHistory() {
        return getScopedRfqs().stream()
                .filter(rfq -> rfq.getStatus() == RfqStatus.APPROVED
                        || rfq.getStatus() == RfqStatus.REJECTED
                        || rfq.getStatus() == RfqStatus.CANCELLED)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<RfqResponseDto> searchRfqs(String keyword, String status) {
        RfqStatus parsedStatus = null;
        if (status != null && !status.isBlank()) {
            try {
                parsedStatus = RfqStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Invalid RFQ status : " + status);
            }
        }

        List<Rfq> rfqs;
        if (currentUserContextService.isDistributor() || currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }

            if (keyword != null && !keyword.isBlank() && parsedStatus != null) {
                rfqs = rfqRepository.findBySupplierCompany_CompanyIdAndStatusAndRfqTypeContainingIgnoreCase(
                        companyId, parsedStatus, keyword);
            } else if (keyword != null && !keyword.isBlank()) {
                rfqs = rfqRepository.findBySupplierCompany_CompanyIdAndRfqTypeContainingIgnoreCase(companyId, keyword);
            } else if (parsedStatus != null) {
                rfqs = rfqRepository.findBySupplierCompany_CompanyIdAndStatus(companyId, parsedStatus);
            } else {
                rfqs = rfqRepository.findBySupplierCompany_CompanyId(companyId);
            }
        } else {
            if (currentUserContextService.isBuyer()) {
                UUID companyId = currentUserContextService.getCurrentCompanyId();
                if (companyId == null) {
                    return List.of();
                }

                if (keyword != null && !keyword.isBlank() && parsedStatus != null) {
                    rfqs = rfqRepository.findByBuyerCompany_CompanyIdAndStatusAndRfqTypeContainingIgnoreCase(
                            companyId, parsedStatus, keyword);
                } else if (keyword != null && !keyword.isBlank()) {
                    rfqs = rfqRepository.findByBuyerCompany_CompanyIdAndRfqTypeContainingIgnoreCase(companyId, keyword);
                } else if (parsedStatus != null) {
                    rfqs = rfqRepository.findByBuyerCompany_CompanyIdAndStatus(companyId, parsedStatus);
                } else {
                    rfqs = rfqRepository.findByBuyerCompany_CompanyId(companyId);
                }
            } else {
                if (keyword != null && !keyword.isBlank() && parsedStatus != null) {
                    rfqs = rfqRepository.findByStatusAndRfqTypeContainingIgnoreCase(parsedStatus, keyword);
                } else if (keyword != null && !keyword.isBlank()) {
                    rfqs = rfqRepository.findByRfqTypeContainingIgnoreCase(keyword);
                } else if (parsedStatus != null) {
                    rfqs = rfqRepository.findByStatus(parsedStatus);
                } else {
                    rfqs = List.of();
                }
            }
        }

        return rfqs.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public Object getRfqResponses(UUID rfqId) {
        findScopedRfqById(rfqId)
                .orElseThrow(() -> new ResourceNotFoundException("RFQ not found"));
        return "Will be implemented from quotation module";
    }

    private List<Rfq> getScopedRfqs() {
        if (currentUserContextService.isDistributor() || currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }
            return rfqRepository.findBySupplierCompany_CompanyId(companyId);
        }

        if (currentUserContextService.isBuyer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return List.of();
            }
            return rfqRepository.findByBuyerCompany_CompanyId(companyId);
        }

        return List.of();
    }

    private Optional<Rfq> findScopedRfqById(UUID rfqId) {
        if (currentUserContextService.isDistributor() || currentUserContextService.isManufacturer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Optional.empty();
            }
            return rfqRepository.findByRfqIdAndSupplierCompany_CompanyId(rfqId, companyId);
        }

        if (currentUserContextService.isBuyer()) {
            UUID companyId = currentUserContextService.getCurrentCompanyId();
            if (companyId == null) {
                return Optional.empty();
            }
            return rfqRepository.findByBuyerCompany_CompanyId(companyId).stream()
                    .filter(rfq -> rfq.getRfqId().equals(rfqId)
                            && rfq.getBuyerCompany() != null
                            && companyId.equals(rfq.getBuyerCompany().getCompanyId()))
                    .findFirst();
        }

        return rfqRepository.findById(rfqId);
    }

    private RfqResponseDto mapToResponse(Rfq rfq) {
        RfqResponseDto dto = new RfqResponseDto();
        dto.setRfqId(rfq.getRfqId());

        if (rfq.getRequirement() != null) {
            dto.setRequirementId(rfq.getRequirement().getRequirementId());
            dto.setRequirementTitle(rfq.getRequirement().getTitle());
            dto.setChipName(rfq.getRequirement().getChipCategory());
            dto.setQuantity(rfq.getRequirement().getQuantity());
            dto.setLeadTime(rfq.getRequirement().getExpectedTimeline());
            dto.setTechnicalRequirements(rfq.getRequirement().getTechnicalSpecifications());
            dto.setBudget(rfq.getRequirement().getBudget());
        }

        if (rfq.getBuyerCompany() != null) {
            dto.setBuyerCompanyId(rfq.getBuyerCompany().getCompanyId());
            dto.setBuyerCompanyName(rfq.getBuyerCompany().getCompanyName());
        }

        if (rfq.getSupplierCompany() != null) {
            dto.setSupplierCompanyId(rfq.getSupplierCompany().getCompanyId());
            dto.setSupplierCompanyName(rfq.getSupplierCompany().getCompanyName());
        }

        dto.setRfqType(rfq.getRfqType());
        dto.setPriority(rfq.getPriority());
        dto.setStatus(rfq.getStatus());
        return dto;
    }

    private void notifySales(Rfq rfq, String title, String description) {
        if (rfq.getSupplierCompany() == null) {
            return;
        }

        notificationDispatcher.notifyManufacturerRoles(
                rfq.getSupplierCompany().getCompanyId(),
                List.of("MANUFACTURER", "SALES"),
                title,
                description,
                "RFQ");
    }

    private void createFeasibilityIfMissing(Rfq rfq) {
        if (rfq.getRequirement() == null
                || feasibilityAnalysisRepository.findByRequirementRequirementId(
                        rfq.getRequirement().getRequirementId()).isPresent()) {
            return;
        }

        if (currentUserContextService.getCurrentUser() == null) {
            return;
        }

        User analyst = userRepository.findByEmail(currentUserContextService.getCurrentUser().getEmail())
                .orElse(null);
        if (analyst == null) {
            return;
        }

        FeasibilityAnalysis analysis = new FeasibilityAnalysis();
        analysis.setRequirement(rfq.getRequirement());
        analysis.setAnalyst(analyst);
        analysis.setFeasibilityStatus("PENDING");
        analysis.setRemarks("Auto-created after RFQ approval: " + rfq.getRfqId());
        feasibilityAnalysisRepository.save(analysis);
    }
}
