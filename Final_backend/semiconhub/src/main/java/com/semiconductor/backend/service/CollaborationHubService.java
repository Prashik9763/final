package com.semiconductor.backend.service;


import java.util.List;

import java.util.UUID;

import com.semiconductor.backend.dto.request.CreateCollaborationHubRequestDto;
import com.semiconductor.backend.dto.request.UpdateCollaborationHubRequestDto;
import com.semiconductor.backend.dto.response.CollaborationHubResponseDto;

public interface CollaborationHubService {

    CollaborationHubResponseDto createCollaborationHub(
            CreateCollaborationHubRequestDto request);

    CollaborationHubResponseDto getCollaborationHubById(
            UUID collaborationId);

    List<CollaborationHubResponseDto>
            getAllCollaborationHubs();

    CollaborationHubResponseDto updateCollaborationHub(
            UUID collaborationId,
            UpdateCollaborationHubRequestDto request);

    void deleteCollaborationHub(
            UUID collaborationId);
    
    List<CollaborationHubResponseDto> getCollaborationsByProject(
            UUID projectId);
    
    List<CollaborationHubResponseDto> getCollaborationsByCompany(
            UUID companyId);
    
    CollaborationHubResponseDto updateNdaStatus(
            UUID collaborationId,
            String ndaStatus);
}
