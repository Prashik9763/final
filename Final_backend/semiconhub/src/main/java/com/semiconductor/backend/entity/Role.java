package com.semiconductor.backend.entity;

import java.util.List;
import java.util.UUID;

import com.semiconductor.backend.enums.Status;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "roles")
public class Role extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "role_id")
    private UUID roleId;

    @Column(
            name = "role_name",
            nullable = false,
            unique = true)
    private String roleName;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;
    
    @Column(name = "role_description")
    private String roleDescription;

    @OneToMany(mappedBy = "role")
    private List<RolePermission> rolePermissions;
    
    @OneToMany(mappedBy = "role")
    private List<User> users;
}

