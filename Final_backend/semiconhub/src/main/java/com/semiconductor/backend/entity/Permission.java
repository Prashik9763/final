package com.semiconductor.backend.entity;

import java.util.List;
import java.util.UUID;


import jakarta.persistence.*;
import com.semiconductor.backend.enums.Status;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "permissions")
public class Permission extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "permission_id")
    private UUID permissionId;

    @Column(
            name = "permission_name",
            nullable = false,
            unique = true)
    private String permissionName;

    @Column(
            name = "module_name",
            nullable = false)
    private String moduleName;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;

    @OneToMany(mappedBy = "permission")
    private List<RolePermission> rolePermissions;
}

