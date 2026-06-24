package com.semiconductor.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.semiconductor.backend.dto.request.RegisterRequestDto;
import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.service.AuthService;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.UserRepository;

@SpringBootTest
public class AuthServiceTest2 {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Test
    public void testRegisterNewUser() {
        System.out.println("Starting testRegisterNewUser...");
        try {
            RegisterRequestDto req = new RegisterRequestDto();
            req.setCompanyName("Test Company");
            req.setCompanyType(CompanyType.DISTRIBUTOR);
            // I removed the invalid setter methods based on the compilation failure
            req.setAdminRole("CEO");
            req.setFullName("Test User");
            req.setEmail("test_new_register_2@gmail.com");
            req.setPassword("Password123!");
            req.setPhoneNumber("1234567890");

            authService.register(req);

            User user = userRepository.findByEmail("test_new_register_2@gmail.com").orElse(null);
            if (user != null) {
                System.out.println("NEW USER REGISTERED.");
                System.out.println("User role ID: " + user.getRole().getRoleId());
                System.out.println("User role Name: " + user.getRole().getRoleName());
            } else {
                System.out.println("Failed to find new user in DB.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
