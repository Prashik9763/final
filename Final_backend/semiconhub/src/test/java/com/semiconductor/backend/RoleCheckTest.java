package com.semiconductor.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.repository.RoleRepository;
import com.semiconductor.backend.enums.Status;
import java.util.Optional;

@SpringBootTest
public class RoleCheckTest {

    @Autowired
    private RoleRepository roleRepository;

    @Test
    public void testRole() {
        System.out.println("Starting testRole...");
        
        Optional<Role> buyerRole = roleRepository.findByRoleName("BUYER");
        if (buyerRole.isPresent()) {
            System.out.println("BUYER role found! ID: " + buyerRole.get().getRoleId() + " Name: " + buyerRole.get().getRoleName());
        } else {
            System.out.println("BUYER role NOT found. Creating...");
            Role role = new Role();
            role.setRoleName("BUYER");
            role.setStatus(Status.ACTIVE);
            role.setRoleDescription("BUYER access");
            role = roleRepository.save(role);
            System.out.println("Created BUYER role. ID: " + role.getRoleId() + " Name: " + role.getRoleName());
        }

        System.out.println("All roles in DB:");
        roleRepository.findAll().forEach(r -> {
            System.out.println("Role ID: " + r.getRoleId() + " Name: " + r.getRoleName());
        });
    }
}
