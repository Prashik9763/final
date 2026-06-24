package com.semiconductor.backend.entity;


import java.util.UUID;

import com.semiconductor.backend.enums.QcStatus;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "qc_reports")
public class QcReport extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "qc_report_id")
    private UUID qcReportId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id")
    private ProductionBatch batch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspector_id")
    private User inspector;

    @Column(name = "qc_status")
    @Enumerated(EnumType.STRING)
    private QcStatus qcStatus;

    @Column(name = "defect_notes")
    private String defectNotes;
}

