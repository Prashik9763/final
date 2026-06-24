package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.entity.UserSession;
import com.semiconductor.backend.repository.UserSessionRepository;

class UserSessionControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private UserSessionRepository
            userSessionRepository;

    private User createUser() {

        Company company =
                testDataFactory.createCompany();

        Role role =
                testDataFactory.createRole();

        Department department =
                testDataFactory.createDepartment(
                        company);

        return testDataFactory.createUser(
                company,
                role,
                department);
    }

    private UserSession createSession() {

        User user =
                createUser();

        UserSession session =
                new UserSession();

        session.setUser(user);

        session.setLoginTime(
                LocalDateTime.now());

        session.setLogoutTime(
                LocalDateTime.now().plusHours(1));

        session.setIpAddress(
                "127.0.0.1");

        return userSessionRepository.save(
                session);
    }

    @Test
    void createUserSessionShouldPersist()
            throws Exception {

        User user =
                createUser();

        String requestBody = """
        {
          "userId":"%s",
          "loginTime":"2026-01-01T10:00:00",
          "logoutTime":"2026-01-01T12:00:00",
          "ipAddress":"127.0.0.1"
        }
        """.formatted(
                user.getUserId());

        mockMvc.perform(
                post("/api/v1/user-sessions")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(
                        status().isOk());

        assertTrue(
                userSessionRepository.count() > 0);
    }

    @Test
    void createUserSessionShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "userId":"%s",
          "loginTime":"2026-01-01T10:00:00",
          "logoutTime":"2026-01-01T12:00:00",
          "ipAddress":"127.0.0.1"
        }
        """.formatted(
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/user-sessions")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllUserSessionsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/user-sessions"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getUserSessionByIdShouldReturnData()
            throws Exception {

        UserSession session =
                createSession();

        mockMvc.perform(
                get("/api/v1/user-sessions/"
                        + session.getSessionId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getUserSessionByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/user-sessions/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateUserSessionShouldReturnData()
            throws Exception {

        UserSession session =
                createSession();

        String requestBody = """
        {
          "logoutTime":"2026-01-01T15:00:00",
          "ipAddress":"192.168.1.100"
        }
        """;

        mockMvc.perform(
                put("/api/v1/user-sessions/"
                        + session.getSessionId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateUserSessionShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "logoutTime":"2026-01-01T15:00:00",
          "ipAddress":"192.168.1.100"
        }
        """;

        mockMvc.perform(
                put("/api/v1/user-sessions/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void deleteUserSessionShouldExecute()
            throws Exception {

        UserSession session =
                createSession();

        mockMvc.perform(
                delete("/api/v1/user-sessions/"
                        + session.getSessionId()))
                .andExpect(
                        status().isOk());
    }
}