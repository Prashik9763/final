package com.semiconductor.backend.entity;


import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "feasibility_analyses")
public class FeasibilityAnalysis extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "feasibility_id")
    private UUID feasibilityId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requirement_id")
    private Requirement requirement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analyst_id")
    private User analyst;

    @Column(name = "feasibility_status")
    private String feasibilityStatus;

    @Column(name = "estimated_cost")
    private BigDecimal estimatedCost;

    @Column(name = "estimated_duration_days")
    private Integer estimatedDurationDays;

    @Column(name = "remarks")
    private String remarks;
}
