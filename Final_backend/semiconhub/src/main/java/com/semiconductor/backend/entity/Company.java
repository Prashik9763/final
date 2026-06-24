package com.semiconductor.backend.entity;

import java.util.UUID;

import com.semiconductor.backend.enums.CompanyStatus;
import com.semiconductor.backend.enums.CompanyType;
import java.util.List;

import jakarta.persistence.OneToMany;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "companies")
public class Company extends BaseEntity {

    @Id
    @GeneratedValue
    @Column(name = "company_id")
    private UUID companyId;

    @Column(
            name = "company_name",
            nullable = false)
    private String companyName;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "company_type",
            nullable = false)
    private CompanyType companyType;

    @Column(name = "industry")
    private String industry;

    @Column(
            name = "gst_number",
            unique = true)
    private String gstNumber;

    @Column(
            name = "email",
            unique = true)
    private String email;

    @Column(name = "contact_number")
    private String contactNumber;

    @Column(name = "website")
    private String website;

    @Column(name = "address")
    private String address;

    @Column(name = "country")
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private CompanyStatus status;
    
    @OneToMany(
            mappedBy = "company")
    private List<Department> departments;
    
    @OneToMany(mappedBy = "company")
    private List<User> users;
}

