package com.semiconductor.backend.serviceimpl;


import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateMessageRequestDto;
import com.semiconductor.backend.dto.request.UpdateMessageRequestDto;
import com.semiconductor.backend.dto.response.MessageCollaborationContextResponseDto;
import com.semiconductor.backend.dto.response.MessageConversationBootstrapResponseDto;
import com.semiconductor.backend.dto.response.MessageParticipantResponseDto;
import com.semiconductor.backend.dto.response.MessageResponseDto;
import com.semiconductor.backend.dto.response.RealtimeEventResponseDto;
import com.semiconductor.backend.entity.CollaborationHub;
import com.semiconductor.backend.entity.Contract;
import com.semiconductor.backend.entity.Message;
import com.semiconductor.backend.entity.Project;
import com.semiconductor.backend.entity.ProjectEngineer;
import com.semiconductor.backend.entity.Proposal;
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.UserStatus;
import com.semiconductor.backend.repository.CollaborationHubRepository;
import com.semiconductor.backend.repository.ContractRepository;
import com.semiconductor.backend.repository.MessageRepository;
import com.semiconductor.backend.repository.ProjectEngineerRepository;
import com.semiconductor.backend.repository.ProjectRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.MessageService;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Service
public class MessageServiceImpl
        implements MessageService {

    private final MessageRepository repository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ProjectEngineerRepository projectEngineerRepository;
    private final CollaborationHubRepository collaborationHubRepository;
    private final ContractRepository contractRepository;
    private final com.semiconductor.backend.service.RealtimeSocketRegistry realtimeSocketRegistry;

    public MessageServiceImpl(
            MessageRepository repository,
            UserRepository userRepository,
            ProjectRepository projectRepository,
            ProjectEngineerRepository projectEngineerRepository,
            CollaborationHubRepository collaborationHubRepository,
            ContractRepository contractRepository,
            com.semiconductor.backend.service.RealtimeSocketRegistry realtimeSocketRegistry) {

        this.repository = repository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.projectEngineerRepository = projectEngineerRepository;
        this.collaborationHubRepository = collaborationHubRepository;
        this.contractRepository = contractRepository;
        this.realtimeSocketRegistry = realtimeSocketRegistry;
    }

    @Override
    public MessageResponseDto createMessage(
            CreateMessageRequestDto request) {

        User sender =
                userRepository.findById(
                        request.getSenderId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Sender not found"));

        User receiver =
                userRepository.findById(
                        request.getReceiverId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Receiver not found"));

        Message message =
                new Message();

        message.setSender(sender);
        message.setReceiver(receiver);
        message.setRelatedEntityType(
                request.getRelatedEntityType());
        message.setRelatedEntityId(
                request.getRelatedEntityId());
        message.setMessageText(
                request.getMessageText());

        message.setSentAt(
                java.time.LocalDateTime.now());

        MessageResponseDto response = mapToResponse(
                repository.save(message));
        broadcastMessage(response);
        return response;
    }

    @Override
    public MessageResponseDto getMessageById(
            UUID messageId) {

        return mapToResponse(
                repository.findById(messageId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Message not found")));
    }

    @Override
    public List<MessageResponseDto> getAllMessages() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public MessageResponseDto updateMessage(
            UUID messageId,
            UpdateMessageRequestDto request) {

        Message message =
                repository.findById(messageId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Message not found"));

        if (request.getMessageText() != null) {
            message.setMessageText(
                    request.getMessageText());
        }

        return mapToResponse(
                repository.save(message));
    }

    @Override
    public void deleteMessage(UUID messageId) {

        if (!repository.existsById(messageId)) {
            throw new ResourceNotFoundException("Message not found");
        }

        repository.deleteById(messageId);
    }

    private MessageResponseDto mapToResponse(
            Message message) {

        MessageResponseDto dto =
                new MessageResponseDto();

        dto.setMessageId(message.getMessageId());
        dto.setSenderId(message.getSender().getUserId());
        dto.setSenderName(message.getSender().getFullName());
        dto.setReceiverId(message.getReceiver().getUserId());
        dto.setReceiverName(message.getReceiver().getFullName());
        dto.setRelatedEntityType(message.getRelatedEntityType());
        dto.setRelatedEntityId(message.getRelatedEntityId());
        dto.setMessageText(message.getMessageText());
        dto.setSentAt(message.getSentAt());

        return dto;
    }
    
    @Override
    public List<MessageResponseDto> getMessagesByEntity(
            String relatedEntityType,
            UUID relatedEntityId) {

        return repository
                .findByRelatedEntityTypeAndRelatedEntityId(
                        relatedEntityType,
                        relatedEntityId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<MessageResponseDto> getConversation(
            UUID senderId,
            UUID receiverId) {

        return repository
                .findConversation(
                        senderId,
                        receiverId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<MessageResponseDto> getPagedMessages(Pageable pageable) {
        return repository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<MessageResponseDto> getPagedMessages(
            String actorEmail,
            Pageable pageable) {

        User actor = getUserByEmail(actorEmail);

        return repository.findBySender_UserIdOrReceiver_UserId(
                        actor.getUserId(),
                        actor.getUserId(),
                        pageable)
                .map(this::mapToResponse);
    }

    @Override
    public List<MessageParticipantResponseDto> getParticipantDirectory(
            String actorEmail) {

        User actor = getUserByEmail(actorEmail);
        Map<UUID, MessageParticipantResponseDto> participants =
                new LinkedHashMap<>();

        for (MessageCollaborationContextResponseDto context :
                getCollaborationContexts(actorEmail)) {
            enrichParticipantsFromContext(
                    actor,
                    context,
                    participants);
        }

        return participants.values()
                .stream()
                .sorted(Comparator
                        .comparing(MessageParticipantResponseDto::isExistingConversation)
                        .reversed()
                        .thenComparing(participant ->
                                participant.getUserName() == null
                                        ? ""
                                        : participant.getUserName(),
                                String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    @Override
    public List<MessageCollaborationContextResponseDto> getCollaborationContexts(
            String actorEmail) {

        User actor = getUserByEmail(actorEmail);
        List<Project> accessibleProjects =
                getAccessibleProjects(actor);
        List<Contract> accessibleContracts =
                getAccessibleContracts(actor);
        Map<String, MessageCollaborationContextResponseDto> contexts =
                new LinkedHashMap<>();

        for (Project project : accessibleProjects) {
            addContext(contexts, buildProjectContext(project));

            Requirement requirement =
                    resolveRequirement(project);
            if (requirement != null) {
                addContext(contexts, buildRequirementContext(requirement));
            }

            Proposal proposal = project.getProposal();
            if (proposal != null) {
                addContext(contexts, buildProposalContext(proposal));
            }
        }

        for (Contract contract : accessibleContracts) {
            addContext(contexts, buildContractContext(contract));
        }

        return new ArrayList<>(contexts.values());
    }

    @Override
    public MessageConversationBootstrapResponseDto getConversationBootstrap(
            String actorEmail,
            UUID participantId) {

        User actor = getUserByEmail(actorEmail);
        List<MessageParticipantResponseDto> directory =
                getParticipantDirectory(actorEmail);
        MessageParticipantResponseDto participant =
                directory.stream()
                        .filter(item -> participantId.equals(item.getUserId()))
                        .findFirst()
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Participant not found in scoped directory"));

        MessageConversationBootstrapResponseDto response =
                new MessageConversationBootstrapResponseDto();
        response.setParticipant(participant);
        response.setExistingConversation(
                participant.isExistingConversation());
        response.setMessages(
                repository.findConversation(
                                actor.getUserId(),
                                participantId)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList()));

        MessageCollaborationContextResponseDto context =
                new MessageCollaborationContextResponseDto();
        context.setRelatedEntityType(participant.getRelatedEntityType());
        context.setRelatedEntityId(participant.getRelatedEntityId());
        context.setRelatedEntityName(participant.getRelatedEntityName());
        context.setScopeLabel(participant.getCompanyName());
        response.setCollaborationContext(context);

        return response;
    }

    private void enrichParticipantsFromContext(
            User actor,
            MessageCollaborationContextResponseDto context,
            Map<UUID, MessageParticipantResponseDto> participants) {

        if ("PROJECT".equalsIgnoreCase(context.getRelatedEntityType())) {
            Project project = projectRepository.findById(
                            context.getRelatedEntityId())
                    .orElse(null);
            if (project == null) {
                return;
            }

            addUserParticipant(actor, project.getProposal() == null
                    ? null
                    : project.getProposal().getDesigner(), context, participants);

            for (ProjectEngineer assignment :
                    projectEngineerRepository.findByProjectProjectId(
                            project.getProjectId())) {
                addUserParticipant(
                        actor,
                        assignment.getEngineer(),
                        context,
                        participants);
            }

            Requirement requirement = resolveRequirement(project);
            if (requirement != null) {
                addUserParticipant(
                        actor,
                        requirement.getCreatedBy(),
                        context,
                        participants);
            }

            for (CollaborationHub collaboration :
                    collaborationHubRepository.findByProject_ProjectId(
                            project.getProjectId())) {
                if (collaboration.getManufacturerCompany() == null) {
                    continue;
                }

                addCompanyParticipants(
                        actor,
                        collaboration.getManufacturerCompany(),
                        context,
                        participants);
            }
        }

        if ("REQUIREMENT".equalsIgnoreCase(context.getRelatedEntityType())) {
            Project project = findProjectByRequirementId(
                    context.getRelatedEntityId());
            if (project != null) {
                enrichParticipantsFromContext(
                        actor,
                        buildProjectContext(project),
                        participants);
            }
        }

        if ("CONTRACT".equalsIgnoreCase(context.getRelatedEntityType())) {
            Contract contract = findAccessibleContract(actor, context.getRelatedEntityId());
            if (contract == null) {
                return;
            }

            addCompanyParticipants(
                    actor,
                    contract.getBuyerCompany(),
                    context,
                    participants);
            addCompanyParticipants(
                    actor,
                    contract.getSupplierCompany(),
                    context,
                    participants);
        }
    }

    private List<Contract> getAccessibleContracts(
            User actor) {

        if (actor.getCompany() == null
                || actor.getCompany().getCompanyId() == null) {
            return List.of();
        }

        LinkedHashSet<Contract> contracts = new LinkedHashSet<>();
        contracts.addAll(
                contractRepository.findByBuyerCompany_CompanyId(
                                actor.getCompany().getCompanyId()));
        contracts.addAll(
                contractRepository.findBySupplierCompany_CompanyId(
                                actor.getCompany().getCompanyId()));
        return new ArrayList<>(contracts);
    }

    private Contract findAccessibleContract(
            User actor,
            UUID contractId) {

        return getAccessibleContracts(actor)
                .stream()
                .filter(contract -> contractId.equals(contract.getContractId()))
                .findFirst()
                .orElse(null);
    }

    private MessageCollaborationContextResponseDto buildContractContext(
            Contract contract) {

        MessageCollaborationContextResponseDto dto =
                new MessageCollaborationContextResponseDto();
        dto.setRelatedEntityType("CONTRACT");
        dto.setRelatedEntityId(contract.getContractId());
        String contractName = contract.getRfq() != null
                ? contract.getRfq().getRfqId().toString()
                : contract.getContractId().toString();
        dto.setRelatedEntityName(contractName);
        dto.setScopeLabel(contract.getContractStatus() == null
                ? null
                : contract.getContractStatus().name());
        return dto;
    }

    private void addCompanyParticipants(
            User actor,
            com.semiconductor.backend.entity.Company company,
            MessageCollaborationContextResponseDto context,
            Map<UUID, MessageParticipantResponseDto> participants) {

        if (company == null || company.getCompanyId() == null) {
            return;
        }

        for (User companyUser :
                userRepository.findByCompany_CompanyIdAndStatus(
                        company.getCompanyId(),
                        UserStatus.ACTIVE)) {
            addUserParticipant(actor, companyUser, context, participants);
        }
    }

    private void addUserParticipant(
            User actor,
            User candidate,
            MessageCollaborationContextResponseDto context,
            Map<UUID, MessageParticipantResponseDto> participants) {

        if (candidate == null
                || candidate.getUserId() == null
                || actor.getUserId().equals(candidate.getUserId())
                || candidate.getStatus() != UserStatus.ACTIVE) {
            return;
        }

        MessageParticipantResponseDto existing =
                participants.get(candidate.getUserId());
        boolean hasConversation =
                repository.existsBySender_UserIdAndReceiver_UserIdOrSender_UserIdAndReceiver_UserId(
                        actor.getUserId(),
                        candidate.getUserId(),
                        candidate.getUserId(),
                        actor.getUserId());

        if (existing != null) {
            if (!existing.isExistingConversation() && hasConversation) {
                existing.setExistingConversation(true);
            }
            return;
        }

        MessageParticipantResponseDto participant =
                new MessageParticipantResponseDto();
        participant.setUserId(candidate.getUserId());
        participant.setUserName(candidate.getFullName());
        participant.setRoleName(candidate.getRole() == null
                ? null
                : candidate.getRole().getRoleName());
        participant.setCompanyId(candidate.getCompany() == null
                ? null
                : candidate.getCompany().getCompanyId());
        participant.setCompanyName(candidate.getCompany() == null
                ? null
                : candidate.getCompany().getCompanyName());
        participant.setRelatedEntityType(context.getRelatedEntityType());
        participant.setRelatedEntityId(context.getRelatedEntityId());
        participant.setRelatedEntityName(context.getRelatedEntityName());
        participant.setExistingConversation(hasConversation);
        participants.put(candidate.getUserId(), participant);
    }

    private List<Project> getAccessibleProjects(
            User actor) {

        if (actor.getCompany() == null
                || actor.getCompany().getCompanyId() == null) {
            return List.of();
        }

        if (isDesignManagement(actor)) {
            return projectRepository.findDesignHouseProjectsByCompanyId(
                    actor.getCompany().getCompanyId());
        }

        LinkedHashSet<Project> projects = new LinkedHashSet<>();
        projects.addAll(
                projectEngineerRepository.findByEngineer_UserId(
                                actor.getUserId())
                        .stream()
                        .map(ProjectEngineer::getProject)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList()));

        projects.addAll(
                projectRepository.findDesignHouseProjectsByCompanyId(
                                actor.getCompany().getCompanyId())
                        .stream()
                        .filter(project -> isActorDirectlyLinked(actor, project))
                        .collect(Collectors.toList()));

        for (CollaborationHub collaborationHub :
                collaborationHubRepository.findByManufacturerCompany_CompanyId(
                        actor.getCompany().getCompanyId())) {
            if (collaborationHub.getProject() != null) {
                projects.add(collaborationHub.getProject());
            }
        }

        return new ArrayList<>(projects);
    }

    private boolean isActorDirectlyLinked(
            User actor,
            Project project) {

        Proposal proposal = project.getProposal();
        if (proposal != null
                && proposal.getDesigner() != null
                && actor.getUserId().equals(
                        proposal.getDesigner().getUserId())) {
            return true;
        }

        return projectEngineerRepository.findByProjectProjectId(
                        project.getProjectId())
                .stream()
                .map(ProjectEngineer::getEngineer)
                .filter(Objects::nonNull)
                .anyMatch(engineer ->
                        actor.getUserId().equals(
                                engineer.getUserId()));
    }

    private boolean isDesignManagement(
            User actor) {

        String roleName = actor.getRole() == null
                ? ""
                : actor.getRole().getRoleName();

        return "DESIGN_HOUSE".equalsIgnoreCase(roleName)
                || roleName.toUpperCase().contains("MANAGEMENT");
    }

    private MessageCollaborationContextResponseDto buildProjectContext(
            Project project) {

        MessageCollaborationContextResponseDto dto =
                new MessageCollaborationContextResponseDto();
        dto.setRelatedEntityType("PROJECT");
        dto.setRelatedEntityId(project.getProjectId());
        dto.setRelatedEntityName(project.getProjectName());
        dto.setScopeLabel(project.getProjectStatus());
        return dto;
    }

    private MessageCollaborationContextResponseDto buildRequirementContext(
            Requirement requirement) {

        MessageCollaborationContextResponseDto dto =
                new MessageCollaborationContextResponseDto();
        dto.setRelatedEntityType("REQUIREMENT");
        dto.setRelatedEntityId(requirement.getRequirementId());
        dto.setRelatedEntityName(requirement.getTitle());
        dto.setScopeLabel(requirement.getStatus() == null
                ? null
                : requirement.getStatus().name());
        return dto;
    }

    private MessageCollaborationContextResponseDto buildProposalContext(
            Proposal proposal) {

        MessageCollaborationContextResponseDto dto =
                new MessageCollaborationContextResponseDto();
        dto.setRelatedEntityType("PROPOSAL");
        dto.setRelatedEntityId(proposal.getProposalId());
        dto.setRelatedEntityName(proposal.getProposalTitle());
        dto.setScopeLabel(proposal.getProposalStatus());
        return dto;
    }

    private void addContext(
            Map<String, MessageCollaborationContextResponseDto> contexts,
            MessageCollaborationContextResponseDto context) {

        String key =
                context.getRelatedEntityType()
                        + ":"
                        + context.getRelatedEntityId();
        contexts.putIfAbsent(key, context);
    }

    private Requirement resolveRequirement(
            Project project) {

        if (project.getProposal() == null
                || project.getProposal().getFeasibilityAnalysis() == null) {
            return null;
        }

        return project.getProposal()
                .getFeasibilityAnalysis()
                .getRequirement();
    }

    private Project findProjectByRequirementId(
            UUID requirementId) {

        return projectRepository.findAll()
                .stream()
                .filter(project -> {
                    Requirement requirement =
                            resolveRequirement(project);
                    return requirement != null
                            && requirementId.equals(
                                    requirement.getRequirementId());
                })
                .findFirst()
                .orElse(null);
    }

    private User getUserByEmail(
            String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with email: " + email));
    }

    private void broadcastMessage(MessageResponseDto response) {
        RealtimeEventResponseDto event = new RealtimeEventResponseDto();
        event.setEventType("chat");
        event.setMessageId(response.getMessageId());
        event.setSenderId(response.getSenderId());
        event.setSenderName(response.getSenderName());
        event.setReceiverId(response.getReceiverId());
        event.setRelatedEntityType(response.getRelatedEntityType());
        event.setRelatedEntityId(response.getRelatedEntityId());
        event.setMessageText(response.getMessageText());
        event.setCreatedAt(response.getSentAt());
        realtimeSocketRegistry.publishToUsers(List.of(response.getSenderId(), response.getReceiverId()), event);
    }
}
