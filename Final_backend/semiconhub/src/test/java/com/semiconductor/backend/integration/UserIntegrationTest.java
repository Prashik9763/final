package com.semiconductor.backend.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.UserRepository;

@SpringBootTest
@org.springframework.test.context.ActiveProfiles("test")
public class UserIntegrationTest {

    @Autowired
    private UserRepository userRepository;
    
    
}