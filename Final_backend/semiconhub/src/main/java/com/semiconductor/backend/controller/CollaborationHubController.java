package com.semiconductor.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.semiconductor.backend.common.response.ApiResponse;
import com.semiconductor.backend.dto.request.CreateCollaborationHubRequestDto;
import com.semiconductor.backend.dto.request.UpdateCollaborationHubRequestDto;
import com.semiconductor.backend.dto.response.CollaborationHubResponseDto;
import com.semiconductor.backend.service.CollaborationHubService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/collaboration-hubs")
@SecurityRequirement(name = "bearerAuth")
public class CollaborationHubController {

    private final CollaborationHubService service;

    public CollaborationHubController(
            CollaborationHubService service) {

        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CollaborationHubResponseDto>>
            createCollaborationHub(
                    @Valid
                    @RequestBody
                    CreateCollaborationHubRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Collaboration created successfully",
                        service.createCollaborationHub(request)));
    }

    @GetMapping("/{collaborationId}")
    public ResponseEntity<ApiResponse<CollaborationHubResponseDto>>
            getCollaborationHubById(
                    @PathVariable UUID collaborationId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Collaboration fetched successfully",
                        service.getCollaborationHubById(
                                collaborationId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CollaborationHubResponseDto>>>
            getAllCollaborationHubs() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Collaborations fetched successfully",
                        service.getAllCollaborationHubs()));
    }

    @PutMapping("/{collaborationId}")
    public ResponseEntity<ApiResponse<CollaborationHubResponseDto>>
            updateCollaborationHub(
            	
                    @PathVariable UUID collaborationId,
                    @Valid
                    @RequestBody
                    UpdateCollaborationHubRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Collaboration updated successfully",
                        service.updateCollaborationHub(
                                collaborationId,
                                request)));
    }

    @DeleteMapping("/{collaborationId}")
    public ResponseEntity<ApiResponse<String>>
            deleteCollaborationHub(
                    @PathVariable UUID collaborationId) {

        service.deleteCollaborationHub(
                collaborationId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Collaboration deleted successfully",
                        "SUCCESS"));
    }
    
    @GetMapping("/project/{projectId}")
    public ResponseEntity<ApiResponse<List<CollaborationHubResponseDto>>>
            getCollaborationsByProject(
                    @PathVariable UUID projectId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Collaborations fetched successfully",
                        service.getCollaborationsByProject(
                                projectId)));
    }
    
    @GetMapping("/company/{companyId}")
    public ResponseEntity<ApiResponse<List<CollaborationHubResponseDto>>>
            getCollaborationsByCompany(
                    @PathVariable UUID companyId) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Collaborations fetched successfully",
                        service.getCollaborationsByCompany(
                                companyId)));
    }
    
    @PutMapping("/{collaborationId}/nda")
    public ResponseEntity<ApiResponse<CollaborationHubResponseDto>>
            updateNdaStatus(

                    @PathVariable UUID collaborationId,

                    @RequestParam String ndaStatus) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "NDA status updated successfully",
                        service.updateNdaStatus(
                                collaborationId,
                                ndaStatus)));
    }
}

