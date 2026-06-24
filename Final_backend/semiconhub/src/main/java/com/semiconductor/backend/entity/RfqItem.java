package com.semiconductor.backend.entity;


import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "rfq_items")
public class RfqItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "rfq_item_id")
    private UUID rfqItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rfq_id")
    private Rfq rfq;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chip_id")
    private Chip chip;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "expected_price")
    private BigDecimal expectedPrice;
}


