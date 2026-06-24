package com.semiconductor.backend.entity;


import java.util.UUID;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter //lombok
@Setter //lombok
@Entity //Represent table in the database
@Table(name = "collaboration_hub")
public class CollaborationHub extends BaseEntity { //table automatically inherits commmon coloumlms

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "collaboration_id")
    private UUID collaborationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manufacturer_company_id")
    private Company manufacturerCompany;

    @Column(name = "nda_status")
    private String ndaStatus;
  
    @Column(name = "secure_file_path")
    private String secureFilePath;

    @Column(name = "communication_notes")
    private String communicationNotes;

    @Column(name = "collaboration_status")
    private String collaborationStatus;

    
}

