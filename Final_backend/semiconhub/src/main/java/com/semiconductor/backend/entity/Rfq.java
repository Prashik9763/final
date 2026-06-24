package com.semiconductor.backend.entity;

import java.util.List;
import java.util.UUID;

import com.semiconductor.backend.enums.RfqStatus;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "rfqs")
public class Rfq extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "rfq_id")
    private UUID rfqId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requirement_id")
    private Requirement requirement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_company_id")
    private Company buyerCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_company_id")
    private Company supplierCompany;

    @Column(name = "rfq_type")
    private String rfqType;

    @Column(name = "priority")
    private String priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private RfqStatus status;

    @OneToMany(mappedBy = "rfq")
    private List<RfqItem> rfqItems;
}

