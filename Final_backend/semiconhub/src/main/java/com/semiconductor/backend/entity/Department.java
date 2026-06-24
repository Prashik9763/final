package com.semiconductor.backend.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import java.util.List;
import com.semiconductor.backend.enums.Status;
import jakarta.persistence.OneToMany;
@Getter
@Setter
@Entity
@Table(name = "departments")
public class Department extends BaseEntity {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    @Column(name = "department_id")
    private UUID departmentId;

    @Column(
            name = "department_name",
            nullable = false)
    private String departmentName;

    @Column(name = "description")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "company_id",
            nullable = false)
    private Company company;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;
    
    @OneToMany(mappedBy = "department")
    private List<User> users;
}


