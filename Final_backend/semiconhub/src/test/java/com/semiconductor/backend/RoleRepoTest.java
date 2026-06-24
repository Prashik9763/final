package com.semiconductor.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.repository.RoleRepository;
import java.util.Optional;

@SpringBootTest
public class RoleRepoTest {

    @Autowired
    private RoleRepository roleRepository;

    @Test
    public void testFindByRoleName() {
        Optional<Role> role = roleRepository.findByRoleName("DISTRIBUTOR");
        if (role.isPresent()) {
            System.out.println("FOUND DISTRIBUTOR: " + role.get().getRoleId() + " " + role.get().getRoleName());
        } else {
            System.out.println("DISTRIBUTOR NOT FOUND.");
        }
        
        Optional<Role> admin = roleRepository.findByRoleName("ADMIN");
        if (admin.isPresent()) {
            System.out.println("FOUND ADMIN: " + admin.get().getRoleId() + " " + admin.get().getRoleName());
        } else {
            System.out.println("ADMIN NOT FOUND.");
        }
    }
}
