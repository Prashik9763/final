package com.semiconductor.backend.entity;


import java.math.BigDecimal;
import java.util.UUID;

import com.semiconductor.backend.enums.RequirementStatus;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "requirements")
public class Requirement extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "requirement_id")
    private UUID requirementId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_company_id")
    private Company buyerCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "title")
    private String title;

    @Column(name = "requirement_type")
    private String requirementType;

    @Column(name = "chip_category")
    private String chipCategory;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "budget")
    private BigDecimal budget;

    @Column(name = "expected_timeline")
    private String expectedTimeline;

    @Column(name = "technical_specifications")
    private String technicalSpecifications;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private RequirementStatus status;
}



