package com.semiconductor.backend.serviceimpl;


import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.semiconductor.backend.common.exception.BadRequestException;
import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateDocumentRequestDto;
import com.semiconductor.backend.dto.request.UpdateDocumentRequestDto;
import com.semiconductor.backend.dto.response.DocumentResponseDto;
import com.semiconductor.backend.dto.response.RegistrationDocumentUploadResponseDto;
import com.semiconductor.backend.entity.Document;
import com.semiconductor.backend.entity.RegistrationDraft;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.RegistrationDraftStatus;
import com.semiconductor.backend.repository.DocumentRepository;
import com.semiconductor.backend.repository.RegistrationDraftRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.DocumentService;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DocumentServiceImpl
        implements DocumentService {

    private final DocumentRepository repository;
    private final UserRepository userRepository;
    private final RegistrationDraftRepository registrationDraftRepository;

    public DocumentServiceImpl(
            DocumentRepository repository,
            UserRepository userRepository,
            RegistrationDraftRepository registrationDraftRepository) {

        this.repository = repository;
        this.userRepository = userRepository;
        this.registrationDraftRepository = registrationDraftRepository;
    }

    @Override
    public DocumentResponseDto createDocument(
            CreateDocumentRequestDto request) {

        User user =
                userRepository.findById(
                        request.getUploadedBy())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"));

        Document document =
                new Document();

        document.setUploadedBy(user);
        document.setEntityType(request.getEntityType());
        document.setEntityId(request.getEntityId());
        document.setDocumentName(request.getDocumentName());
        document.setFilePath(request.getFilePath());

        return mapToResponse(
                repository.save(document));
    }

    @Override
    public DocumentResponseDto getDocumentById(
            UUID documentId) {

        return mapToResponse(
                repository.findById(documentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Document not found")));
    }

    @Override
    public List<DocumentResponseDto> getAllDocuments() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DocumentResponseDto updateDocument(
            UUID documentId,
            UpdateDocumentRequestDto request) {

        Document document =
                repository.findById(documentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Document not found"));

        if (request.getDocumentName() != null) {
            document.setDocumentName(
                    request.getDocumentName());
        }

        if (request.getFilePath() != null) {
            document.setFilePath(
                    request.getFilePath());
        }

        return mapToResponse(
                repository.save(document));
    }

    @Override
    public void deleteDocument(
            UUID documentId) {

        repository.deleteById(documentId);
    }

    @Override
    public DocumentResponseDto uploadDocument(MultipartFile file, String entityType, UUID entityId, UUID uploadedById) {
        validateUpload(file);

        User user = userRepository.findById(uploadedById)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Document document = storeDocument(file);
        document.setUploadedBy(user);
        document.setEntityType(entityType);
        document.setEntityId(entityId);

        return mapToResponse(repository.save(document));
    }

    @Override
    public RegistrationDocumentUploadResponseDto uploadRegistrationDocument(MultipartFile file) {
        validateUpload(file);

        RegistrationDraft registrationDraft = new RegistrationDraft();
        registrationDraft.setStatus(RegistrationDraftStatus.DOCUMENT_UPLOADED);
        registrationDraft = registrationDraftRepository.save(registrationDraft);

        Document document = storeDocument(file);
        document.setEntityType("REGISTRATION_DRAFT");
        document.setEntityId(registrationDraft.getRegistrationDraftId());

        return new RegistrationDocumentUploadResponseDto(
                registrationDraft.getRegistrationDraftId(),
                mapToResponse(repository.save(document)));
    }

    private void validateUpload(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        if (file.getSize() > 20 * 1024 * 1024) {
            throw new BadRequestException("File size exceeds limit of 20MB");
        }
    }

    private Document storeDocument(MultipartFile file) {
        try {
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String storedFilename = UUID.randomUUID().toString() + fileExtension;
            
            java.io.File uploadsDir = new java.io.File("uploads");
            if (!uploadsDir.exists()) {
                uploadsDir.mkdirs();
            }
            
            java.nio.file.Path destinationPath = java.nio.file.Paths.get("uploads", storedFilename);
            java.nio.file.Files.copy(file.getInputStream(), destinationPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            Document document = new Document();
            document.setDocumentName(originalFilename);
            document.setFilePath(destinationPath.toString());
            document.setUploadedAt(java.time.LocalDateTime.now());
            return document;
        } catch (java.io.IOException e) {
            throw new BadRequestException("Failed to upload file: " + e.getMessage());
        }
    }

    @Override
    public List<DocumentResponseDto> getDocumentsByEntity(String entityType, UUID entityId) {
        return repository.findByEntityTypeAndEntityId(entityType, entityId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ResponseEntity<Resource> getDocumentContent(UUID documentId) {
        Document document = repository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));

        try {
            java.nio.file.Path path = java.nio.file.Paths.get(document.getFilePath());
            if (!java.nio.file.Files.exists(path)) {
                throw new ResourceNotFoundException("Document file not found");
            }

            String contentType = java.nio.file.Files.probeContentType(path);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            InputStreamResource resource = new InputStreamResource(java.nio.file.Files.newInputStream(path));
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header("Content-Disposition", "inline; filename=\"" + document.getDocumentName() + "\"")
                    .body(resource);
        } catch (java.io.IOException ex) {
            throw new BadRequestException("Failed to read document: " + ex.getMessage());
        }
    }

    private DocumentResponseDto mapToResponse(
            Document document) {

        DocumentResponseDto dto =
                new DocumentResponseDto();

        dto.setDocumentId(document.getDocumentId());
        if (document.getUploadedBy() != null) {
            dto.setUploadedBy(document.getUploadedBy().getUserId());
            dto.setUploadedByName(document.getUploadedBy().getFullName());
        }
        dto.setEntityType(document.getEntityType());
        dto.setEntityId(document.getEntityId());
        dto.setDocumentName(document.getDocumentName());
        dto.setFilePath(document.getFilePath());
        dto.setUploadedAt(document.getUploadedAt());

        return dto;
    }
}

