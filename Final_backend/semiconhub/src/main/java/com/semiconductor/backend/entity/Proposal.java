package com.semiconductor.backend.entity;


import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "proposals")
public class Proposal extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "proposal_id")
    private UUID proposalId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feasibility_id")
    private FeasibilityAnalysis feasibilityAnalysis;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "designer_id")
    private User designer;

    @Column(name = "proposal_title")
    private String proposalTitle;

    @Column(name = "proposal_description")
    private String proposalDescription;

    @Column(name = "estimated_budget")
    private BigDecimal estimatedBudget;

    @Column(name = "proposal_status")
    private String proposalStatus;
}


