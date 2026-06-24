package com.semiconductor.backend.service;


import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.semiconductor.backend.dto.request.CreateDocumentRequestDto;
import com.semiconductor.backend.dto.request.UpdateDocumentRequestDto;
import com.semiconductor.backend.dto.response.DocumentResponseDto;
import com.semiconductor.backend.dto.response.RegistrationDocumentUploadResponseDto;

public interface DocumentService {

    DocumentResponseDto createDocument(
            CreateDocumentRequestDto request);

    DocumentResponseDto getDocumentById(
            UUID documentId);

    List<DocumentResponseDto> getAllDocuments();

    DocumentResponseDto updateDocument(
            UUID documentId,
            UpdateDocumentRequestDto request);

    void deleteDocument(
            UUID documentId);

    DocumentResponseDto uploadDocument(MultipartFile file, String entityType, UUID entityId, UUID uploadedById);

    RegistrationDocumentUploadResponseDto uploadRegistrationDocument(MultipartFile file);

    List<DocumentResponseDto> getDocumentsByEntity(String entityType, UUID entityId);

    ResponseEntity<Resource> getDocumentContent(UUID documentId);
}

