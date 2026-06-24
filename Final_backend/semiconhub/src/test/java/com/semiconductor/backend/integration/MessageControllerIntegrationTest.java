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
import com.semiconductor.backend.entity.Message;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.MessageRepository;

class MessageControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private MessageRepository messageRepository;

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

    private Message createMessage() {

        User sender =
                createUser();

        User receiver =
                createUser();

        Message message =
                new Message();

        message.setSender(
                sender);

        message.setReceiver(
                receiver);

        message.setRelatedEntityType(
                "RFQ");

        message.setRelatedEntityId(
                UUID.randomUUID());

        message.setMessageText(
                "Test Message");

        message.setSentAt(
                java.time.LocalDateTime.now());

        return messageRepository.save(
                message);
    }

    @Test
    void createMessageShouldPersist()
            throws Exception {

        User sender =
                createUser();

        User receiver =
                createUser();

        UUID entityId =
                UUID.randomUUID();

        String requestBody = """
        {
          "senderId":"%s",
          "receiverId":"%s",
          "relatedEntityType":"RFQ",
          "relatedEntityId":"%s",
          "messageText":"Hello Test"
        }
        """.formatted(
                sender.getUserId(),
                receiver.getUserId(),
                entityId);

        mockMvc.perform(
                post("/api/v1/messages")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andDo(print())
                .andExpect(
                        status().isOk());

        assertTrue(
                messageRepository.count() > 0);
    }

    @Test
    void createMessageShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "senderId":"%s",
          "receiverId":"%s",
          "relatedEntityType":"RFQ",
          "relatedEntityId":"%s",
          "messageText":"Hello Test"
        }
        """.formatted(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/messages")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllMessagesShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/messages"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getMessageByIdShouldReturnData()
            throws Exception {

        Message message =
                createMessage();

        mockMvc.perform(
                get("/api/v1/messages/"
                        + message.getMessageId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getMessageByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/messages/"
                        + UUID.randomUUID()))
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateMessageShouldReturnData()
            throws Exception {

        Message message =
                createMessage();

        String requestBody = """
        {
          "messageText":"Updated Message"
        }
        """;

        mockMvc.perform(
                put("/api/v1/messages/"
                        + message.getMessageId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateMessageShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "messageText":"Updated Message"
        }
        """;

        mockMvc.perform(
                put("/api/v1/messages/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void deleteMessageShouldExecute()
            throws Exception {

        Message message =
                createMessage();

        mockMvc.perform(
                delete("/api/v1/messages/"
                        + message.getMessageId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getMessagesByEntityShouldReturnData()
            throws Exception {

        Message message =
                createMessage();

        mockMvc.perform(
                get("/api/v1/messages/entity/"
                        + message.getRelatedEntityType()
                        + "/"
                        + message.getRelatedEntityId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getConversationShouldReturnData()
            throws Exception {

        Message message =
                createMessage();

        mockMvc.perform(
                get("/api/v1/messages/conversation")
                        .param(
                                "senderId",
                                message.getSender()
                                        .getUserId()
                                        .toString())
                        .param(
                                "receiverId",
                                message.getReceiver()
                                        .getUserId()
                                        .toString()))
                .andExpect(
                        status().isOk());
    }
}