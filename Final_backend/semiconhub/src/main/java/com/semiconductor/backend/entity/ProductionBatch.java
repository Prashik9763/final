package com.semiconductor.backend.entity;


import java.util.List;
import java.util.UUID;

import com.semiconductor.backend.enums.Status;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "production_batches")
public class ProductionBatch extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "batch_id")
    private UUID batchId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chip_id")
    private Chip chip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manufacturer_company_id")
    private Company manufacturerCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "batch_code")
    private String batchCode;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "progress_percentage")
    private Integer progressPercentage;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;

    @OneToMany(mappedBy = "batch")
    private List<QcReport> qcReports;

    @OneToMany(mappedBy = "batch")
    private List<ProductionEvent> productionEvents;
}
