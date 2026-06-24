package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Notification;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.NotificationRepository;

class NotificationControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private NotificationRepository notificationRepository;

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

    private Notification createNotification() {

        User user =
                createUser();

        Notification notification =
                new Notification();

        notification.setUser(
                user);

        notification.setTitle(
                "Test Notification");

        notification.setDescription(
                "Test Description");

        notification.setNotificationType(
                "SYSTEM");

        notification.setIsRead(
                false);

        return notificationRepository.save(
                notification);
    }

    @Test
    void createNotificationShouldPersist()
            throws Exception {

        User user =
                createUser();

        String requestBody = """
        {
          "userId":"%s",
          "title":"New Notification",
          "description":"Test Description",
          "notificationType":"SYSTEM"
        }
        """.formatted(
                user.getUserId());

        mockMvc.perform(
                post("/api/v1/notifications")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isOk());

        assertTrue(
                notificationRepository.count() > 0);
    }

    @Test
    void createNotificationShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "userId":"%s",
          "title":"New Notification",
          "description":"Test Description",
          "notificationType":"SYSTEM"
        }
        """.formatted(
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/notifications")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllNotificationsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/notifications"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getNotificationByIdShouldReturnData()
            throws Exception {

        Notification notification =
                createNotification();

        mockMvc.perform(
                get("/api/v1/notifications/"
                        + notification.getNotificationId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getNotificationByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/notifications/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateNotificationShouldReturnData()
            throws Exception {

        Notification notification =
                createNotification();

        String requestBody = """
        {
          "title":"Updated Title",
          "description":"Updated Description",
          "notificationType":"ALERT",
          "isRead":true
        }
        """;

        mockMvc.perform(
                put("/api/v1/notifications/"
                        + notification.getNotificationId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateNotificationShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "title":"Updated Title",
          "description":"Updated Description",
          "notificationType":"ALERT",
          "isRead":true
        }
        """;

        mockMvc.perform(
                put("/api/v1/notifications/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void deleteNotificationShouldExecute()
            throws Exception {

        Notification notification =
                createNotification();

        mockMvc.perform(
                delete("/api/v1/notifications/"
                        + notification.getNotificationId()))
                .andExpect(
                        status().isOk());
    }
}