
package com.semiconductor.backend.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import com.semiconductor.backend.enums.UserStatus;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_id")
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "company_id",
            nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "role_id",
            nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @Column(
            name = "full_name",
            nullable = false)
    private String fullName;

    @Column(name = "job_title")
    private String jobTitle;

    @Column(
            name = "email",
            nullable = false,
            unique = true)
    private String email;

    @Column(
            name = "password_hash",
            nullable = false)
    private String passwordHash;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private UserStatus status;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;
}

