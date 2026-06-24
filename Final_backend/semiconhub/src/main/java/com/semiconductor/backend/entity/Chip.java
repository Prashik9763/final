package com.semiconductor.backend.entity;

import java.math.BigDecimal;
import java.util.UUID;

import com.semiconductor.backend.enums.ChipType;
import com.semiconductor.backend.enums.Status;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "chips")
public class Chip extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "chip_id")
    private UUID chipId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "manufacturer_company_id",
            nullable = false)
    private Company manufacturerCompany;

    @Column(name = "chip_name")
    private String chipName;

    @Enumerated(EnumType.STRING)
    @Column(name = "chip_type")
    private ChipType chipType;

    @Column(name = "technology_node")
    private String technologyNode;

    @Column(name = "voltage")
    private String voltage;

    @Column(name = "package_type")
    private String packageType;

    @Column(name = "stock_quantity")
    private Integer stockQuantity;

    @Column(name = "moq")
    private Integer moq;

    @Column(name = "lead_time")
    private String leadTime;

    @Column(name = "price")
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;
}
