package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.dto.request.UpdateRequirementRequestDto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateRequirementRequestDto;
import com.semiconductor.backend.dto.response.RequirementResponseDto;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.RequirementStatus;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.RequirementRepository;
import com.semiconductor.backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class RequirementServiceImplTest {

    @Mock
    private RequirementRepository requirementRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RequirementServiceImpl service;

    @Test
    void createRequirement_ShouldReturnResponse() {

        UUID companyId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        CreateRequirementRequestDto request =
                new CreateRequirementRequestDto();

        request.setBuyerCompanyId(companyId);
        request.setCreatedBy(userId);
        request.setTitle("Processor");

        Company company = new Company();
        company.setCompanyId(companyId);
        company.setCompanyName("Intel");

        User user = new User();
        user.setUserId(userId);
        user.setFullName("Avani");

        Requirement requirement =
                buildRequirement();

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(requirementRepository.save(
                any(Requirement.class)))
                .thenReturn(requirement);

        RequirementResponseDto response =
                service.createRequirement(request);

        assertNotNull(response);

        verify(requirementRepository)
                .save(any(Requirement.class));
    }

    @Test
    void createRequirement_WhenCompanyNotFound_ShouldThrowException() {

        UUID companyId = UUID.randomUUID();

        CreateRequirementRequestDto request =
                new CreateRequirementRequestDto();

        request.setBuyerCompanyId(companyId);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createRequirement(request));
    }

    @Test
    void createRequirement_WhenUserNotFound_ShouldThrowException() {

        UUID companyId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        CreateRequirementRequestDto request =
                new CreateRequirementRequestDto();

        request.setBuyerCompanyId(companyId);
        request.setCreatedBy(userId);

        Company company = new Company();

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createRequirement(request));
    }

    @Test
    void saveDraftRequirement_ShouldReturnResponse() {

        UUID companyId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        CreateRequirementRequestDto request =
                new CreateRequirementRequestDto();

        request.setBuyerCompanyId(companyId);
        request.setCreatedBy(userId);

        Company company = new Company();
        company.setCompanyId(companyId);

        User user = new User();
        user.setUserId(userId);

        Requirement requirement =
                buildRequirement();

        requirement.setStatus(
                RequirementStatus.DRAFT);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(requirementRepository.save(
                any(Requirement.class)))
                .thenReturn(requirement);

        RequirementResponseDto response =
                service.saveDraftRequirement(
                        request);

        assertNotNull(response);

        assertEquals(
                RequirementStatus.DRAFT,
                response.getStatus());
    }

    @Test
    void saveDraftRequirement_WhenCompanyNotFound_ShouldThrowException() {

        UUID companyId = UUID.randomUUID();

        CreateRequirementRequestDto request =
                new CreateRequirementRequestDto();

        request.setBuyerCompanyId(companyId);

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.saveDraftRequirement(
                        request));
    }

    @Test
    void saveDraftRequirement_WhenUserNotFound_ShouldThrowException() {

        UUID companyId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        CreateRequirementRequestDto request =
                new CreateRequirementRequestDto();

        request.setBuyerCompanyId(companyId);
        request.setCreatedBy(userId);

        Company company = new Company();

        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(company));

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.saveDraftRequirement(
                        request));
    }

    @Test
    void getRequirementById_ShouldReturnResponse() {

        UUID requirementId =
                UUID.randomUUID();

        Requirement requirement =
                buildRequirement();

        requirement.setRequirementId(
                requirementId);

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.of(requirement));

        RequirementResponseDto response =
                service.getRequirementById(
                        requirementId);

        assertNotNull(response);

        assertEquals(
                requirementId,
                response.getRequirementId());
    }

    @Test
    void getRequirementById_WhenNotFound_ShouldThrowException() {

        UUID requirementId =
                UUID.randomUUID();

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getRequirementById(
                        requirementId));
    }

    @Test
    void getAllRequirements_ShouldReturnList() {

        Requirement requirement =
                buildRequirement();

        when(requirementRepository.findAll())
                .thenReturn(
                        List.of(requirement));

        List<RequirementResponseDto> response =
                service.getAllRequirements();

        assertEquals(
                1,
                response.size());
    }
    
    @Test
    void updateRequirement_ShouldUpdateFields() {

        UUID requirementId =
                UUID.randomUUID();

        Requirement requirement =
                buildRequirement();

        requirement.setRequirementId(
                requirementId);

        UpdateRequirementRequestDto request =
                new UpdateRequirementRequestDto();

        request.setTitle(
                "Updated Requirement");

        request.setStatus(
                RequirementStatus.APPROVED);

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.of(requirement));

        when(requirementRepository.save(
                any(Requirement.class)))
                .thenReturn(requirement);

        RequirementResponseDto response =
                service.updateRequirement(
                        requirementId,
                        request);

        assertNotNull(response);

        verify(requirementRepository)
                .save(any(Requirement.class));
    }

    @Test
    void updateRequirement_WhenNotFound_ShouldThrowException() {

        UUID requirementId =
                UUID.randomUUID();

        UpdateRequirementRequestDto request =
                new UpdateRequirementRequestDto();

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.updateRequirement(
                        requirementId,
                        request));
    }

    @Test
    void deleteRequirement_ShouldCancelRequirement() {

        UUID requirementId =
                UUID.randomUUID();

        Requirement requirement =
                buildRequirement();

        requirement.setStatus(
                RequirementStatus.SUBMITTED);

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.of(requirement));

        service.deleteRequirement(
                requirementId);

        verify(requirementRepository)
                .save(requirement);
    }

    @Test
    void deleteRequirement_WhenNotFound_ShouldThrowException() {

        UUID requirementId =
                UUID.randomUUID();

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteRequirement(
                        requirementId));
    }

    @Test
    void deleteRequirement_WhenAlreadyCancelled_ShouldThrowException() {

        UUID requirementId =
                UUID.randomUUID();

        Requirement requirement =
                buildRequirement();

        requirement.setStatus(
                RequirementStatus.CANCELLED);

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.of(requirement));

        assertThrows(
                IllegalStateException.class,
                () -> service.deleteRequirement(
                        requirementId));
    }

    @Test
    void submitRequirement_ShouldSubmitRequirement() {

        UUID requirementId =
                UUID.randomUUID();

        Requirement requirement =
                buildRequirement();

        requirement.setStatus(
                RequirementStatus.DRAFT);

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.of(requirement));

        when(requirementRepository.save(
                any(Requirement.class)))
                .thenReturn(requirement);

        RequirementResponseDto response =
                service.submitRequirement(
                        requirementId);

        assertNotNull(response);

        verify(requirementRepository)
                .save(any(Requirement.class));
    }

    @Test
    void submitRequirement_WhenNotFound_ShouldThrowException() {

        UUID requirementId =
                UUID.randomUUID();

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.submitRequirement(
                        requirementId));
    }

    @Test
    void submitRequirement_WhenCancelled_ShouldThrowException() {

        UUID requirementId =
                UUID.randomUUID();

        Requirement requirement =
                buildRequirement();

        requirement.setStatus(
                RequirementStatus.CANCELLED);

        when(requirementRepository.findById(
                requirementId))
                .thenReturn(Optional.of(requirement));

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.submitRequirement(
                        requirementId));
    }

    @Test
    void getRequirements_ShouldReturnPagedResponse() {

        Requirement requirement =
                buildRequirement();

        Page<Requirement> pageData =
                new PageImpl<>(
                        List.of(requirement));

        when(requirementRepository.findAll(
                any(Pageable.class)))
                .thenReturn(pageData);

        Page<RequirementResponseDto> response =
                service.getRequirements(
                        0,
                        10,
                        "title",
                        "asc");

        assertNotNull(response);

        assertEquals(
                1,
                response.getTotalElements());
    }

    @Test
    void searchRequirements_ShouldReturnPagedResponse() {

        Requirement requirement =
                buildRequirement();

        Page<Requirement> pageData =
                new PageImpl<>(
                        List.of(requirement));

        when(requirementRepository
                .findByTitleContainingIgnoreCase(
                        eq("Processor"),
                        any(Pageable.class)))
                .thenReturn(pageData);

        Page<RequirementResponseDto> response =
                service.searchRequirements(
                        "Processor",
                        0,
                        10);

        assertEquals(
                1,
                response.getTotalElements());
    }

    @Test
    void getRequirementsByCompany_ShouldReturnPagedResponse() {

        UUID companyId =
                UUID.randomUUID();

        Requirement requirement =
                buildRequirement();

        Page<Requirement> pageData =
                new PageImpl<>(
                        List.of(requirement));

        when(requirementRepository
                .findByBuyerCompany_CompanyId(
                        eq(companyId),
                        any(Pageable.class)))
                .thenReturn(pageData);

        Page<RequirementResponseDto> response =
                service.getRequirementsByCompany(
                        companyId,
                        0,
                        10);

        assertEquals(
                1,
                response.getTotalElements());
    }
    
    @Test
    void searchRequirements_WhenNoResults_ShouldReturnEmptyPage() {

        Page<Requirement> page =
                new PageImpl<>(List.of());

        when(requirementRepository
                .findByTitleContainingIgnoreCase(
                        eq("XYZ"),
                        any(Pageable.class)))
                .thenReturn(page);

        Page<RequirementResponseDto> response =
                service.searchRequirements(
                        "XYZ",
                        0,
                        10);

        assertTrue(response.isEmpty());
    }@Test
    void getRequirementsByCompany_WhenNoResults_ShouldReturnEmptyPage() {

        UUID companyId = UUID.randomUUID();

        Page<Requirement> page =
                new PageImpl<>(List.of());

        when(requirementRepository
                .findByBuyerCompany_CompanyId(
                        eq(companyId),
                        any(Pageable.class)))
                .thenReturn(page);

        Page<RequirementResponseDto> response =
                service.getRequirementsByCompany(
                        companyId,
                        0,
                        10);

        assertTrue(response.isEmpty());
    }

    private Requirement buildRequirement() {

        Company company = new Company();
        company.setCompanyId(
                UUID.randomUUID());

        company.setCompanyName(
                "Intel");

        User user = new User();
        user.setUserId(
                UUID.randomUUID());

        user.setFullName(
                "Avani");

        Requirement requirement =
                new Requirement();

        requirement.setRequirementId(
                UUID.randomUUID());

        requirement.setBuyerCompany(
                company);

        requirement.setCreatedBy(
                user);

        requirement.setTitle(
                "Processor Requirement");

        requirement.setStatus(
                RequirementStatus.SUBMITTED);

        return requirement;
    }
}