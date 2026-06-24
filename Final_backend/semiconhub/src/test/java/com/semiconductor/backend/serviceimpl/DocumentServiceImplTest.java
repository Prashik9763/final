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
import com.semiconductor.backend.dto.request.CreateDocumentRequestDto;
import com.semiconductor.backend.dto.request.UpdateDocumentRequestDto;
import com.semiconductor.backend.dto.response.DocumentResponseDto;
import com.semiconductor.backend.entity.Document;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.DocumentRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.serviceimpl.DocumentServiceImpl;

@ExtendWith(MockitoExtension.class)
class DocumentServiceImplTest {

    @Mock
    private DocumentRepository repository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DocumentServiceImpl service;

    @Test
    void createDocument_ShouldReturnResponse() {

        UUID userId = UUID.randomUUID();

        CreateDocumentRequestDto request =
                new CreateDocumentRequestDto();

        request.setUploadedBy(userId);
        request.setEntityType("PROJECT");
        request.setEntityId(UUID.randomUUID());
        request.setDocumentName("Design.pdf");
        request.setFilePath("/docs/design.pdf");

        User user = new User();
        user.setUserId(userId);
        user.setFullName("Admin User");

        Document document = new Document();

        document.setDocumentId(UUID.randomUUID());
        document.setUploadedBy(user);
        document.setEntityType("PROJECT");
        document.setEntityId(request.getEntityId());
        document.setDocumentName("Design.pdf");
        document.setFilePath("/docs/design.pdf");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(repository.save(any(Document.class)))
                .thenReturn(document);

        DocumentResponseDto response =
                service.createDocument(request);

        assertNotNull(response);

        assertEquals(
                "Design.pdf",
                response.getDocumentName());

        verify(repository)
                .save(any(Document.class));
    }

    @Test
    void createDocument_WhenUserNotFound_ShouldThrowException() {

        UUID userId = UUID.randomUUID();

        CreateDocumentRequestDto request =
                new CreateDocumentRequestDto();

        request.setUploadedBy(userId);

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createDocument(request));
    }

    @Test
    void getDocumentById_ShouldReturnResponse() {

        UUID documentId = UUID.randomUUID();

        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setFullName("Admin");

        Document document = new Document();

        document.setDocumentId(documentId);
        document.setUploadedBy(user);

        when(repository.findById(documentId))
                .thenReturn(Optional.of(document));

        DocumentResponseDto response =
                service.getDocumentById(documentId);

        assertNotNull(response);

        assertEquals(
                documentId,
                response.getDocumentId());
    }

    @Test
    void getDocumentById_WhenNotFound_ShouldThrowException() {

        UUID documentId = UUID.randomUUID();

        when(repository.findById(documentId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getDocumentById(documentId));
    }

    @Test
    void updateDocument_ShouldUpdateFields() {

        UUID documentId = UUID.randomUUID();

        User user = new User();
        user.setUserId(UUID.randomUUID());

        Document document = new Document();

        document.setDocumentId(documentId);
        document.setUploadedBy(user);
        document.setDocumentName("Old.pdf");

        UpdateDocumentRequestDto request =
                new UpdateDocumentRequestDto();

        request.setDocumentName("New.pdf");
        request.setFilePath("/new/file.pdf");

        when(repository.findById(documentId))
                .thenReturn(Optional.of(document));

        when(repository.save(any(Document.class)))
                .thenReturn(document);

        DocumentResponseDto response =
                service.updateDocument(
                        documentId,
                        request);

        assertEquals(
                "New.pdf",
                response.getDocumentName());
    }

    @Test
    void deleteDocument_ShouldCallRepository() {

        UUID documentId = UUID.randomUUID();

        service.deleteDocument(documentId);

        verify(repository)
                .deleteById(documentId);
    }

    @Test
    void getAllDocuments_ShouldReturnList() {

        User user = new User();
        user.setUserId(UUID.randomUUID());

        Document document = new Document();

        document.setDocumentId(UUID.randomUUID());
        document.setUploadedBy(user);

        when(repository.findAll())
                .thenReturn(
                        java.util.List.of(document));

        assertEquals(
                1,
                service.getAllDocuments().size());
    }
}