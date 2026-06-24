package com.semiconductor.backend.entity;


import java.math.BigDecimal;
import java.util.UUID;

import com.semiconductor.backend.enums.QuotationStatus;
import com.semiconductor.backend.enums.Status;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "quotations")
public class Quotation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "quotation_id")
    private UUID quotationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rfq_id")
    private Rfq rfq;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quoted_by")
    private User quotedBy;

    @Column(name = "quoted_price")
    private BigDecimal quotedPrice;

    @Column(name = "estimated_delivery")
    private String estimatedDelivery;

    @Column(name = "remarks")
    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "quotation_status")
    private QuotationStatus quotationStatus;
    
}


