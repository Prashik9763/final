package com.semiconductor.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateDocumentRequestDto;
import com.semiconductor.backend.dto.request.UpdateDocumentRequestDto;
import com.semiconductor.backend.dto.response.DocumentResponseDto;
import com.semiconductor.backend.dto.response.RegistrationDocumentUploadResponseDto;
import com.semiconductor.backend.service.DocumentService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/documents")
@SecurityRequirement(name = "bearerAuth")
public class DocumentController {

    private final DocumentService service;

    public DocumentController(
            DocumentService service) {

        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DocumentResponseDto>>
            createDocument(
                    @RequestBody
                    CreateDocumentRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Document created successfully",
                        service.createDocument(request)));
    }

    @GetMapping("/{documentId}")
    public ResponseEntity<ApiResponse<DocumentResponseDto>>
            getDocumentById(
                    @PathVariable UUID documentId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Document fetched successfully",
                        service.getDocumentById(documentId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DocumentResponseDto>>>
            getAllDocuments() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Documents fetched successfully",
                        service.getAllDocuments()));
    }

    @PutMapping("/{documentId}")
    public ResponseEntity<ApiResponse<DocumentResponseDto>>
            updateDocument(
                    @PathVariable UUID documentId,
                    @Valid
                    @RequestBody
                    UpdateDocumentRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Document updated successfully",
                        service.updateDocument(
                                documentId,
                                request)));
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<ApiResponse<String>>
            deleteDocument(
                    @PathVariable UUID documentId) {

        service.deleteDocument(documentId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Document deleted successfully",
                        "SUCCESS"));
    }

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<DocumentResponseDto>>
            uploadDocument(
                    @RequestParam("file") MultipartFile file,
                    @RequestParam("entityType") String entityType,
                    @RequestParam("entityId") UUID entityId,
                    @RequestParam("uploadedBy") UUID uploadedBy) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Document uploaded successfully",
                        service.uploadDocument(file, entityType, entityId, uploadedBy)));
    }

    @PostMapping("/registration-upload")
    public ResponseEntity<ApiResponse<RegistrationDocumentUploadResponseDto>>
            uploadRegistrationDocument(
                    @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Registration document uploaded successfully",
                        service.uploadRegistrationDocument(file)));
    }

    @GetMapping("/entity/{type}/{id}")
    public ResponseEntity<ApiResponse<List<DocumentResponseDto>>>
            getDocumentsByEntity(
                    @PathVariable("type") String entityType,
                    @PathVariable("id") UUID entityId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Documents fetched successfully",
                        service.getDocumentsByEntity(entityType, entityId)));
    }

    @GetMapping("/{documentId}/content")
    public ResponseEntity<Resource> getDocumentContent(
            @PathVariable UUID documentId) {
        return service.getDocumentContent(documentId);
    }
}
