package com.semiconductor.backend.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.dto.request.CreateMessageRequestDto;
import com.semiconductor.backend.dto.request.UpdateMessageRequestDto;
import com.semiconductor.backend.dto.response.MessageResponseDto;
import com.semiconductor.backend.entity.Message;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.MessageRepository;
import com.semiconductor.backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class MessageServiceImplTest {

    @Mock
    private MessageRepository repository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MessageServiceImpl service;

    @Test
    void createMessage_ShouldReturnResponse() {

        UUID senderId = UUID.randomUUID();
        UUID receiverId = UUID.randomUUID();

        CreateMessageRequestDto request =
                new CreateMessageRequestDto();

        request.setSenderId(senderId);
        request.setReceiverId(receiverId);
        request.setRelatedEntityType("PROJECT");
        request.setRelatedEntityId(UUID.randomUUID());
        request.setMessageText("Hello");

        User sender = new User();
        sender.setUserId(senderId);
        sender.setFullName("Sender");

        User receiver = new User();
        receiver.setUserId(receiverId);
        receiver.setFullName("Receiver");

        Message message = new Message();

        message.setMessageId(UUID.randomUUID());
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setMessageText("Hello");
        message.setRelatedEntityType("PROJECT");
        message.setRelatedEntityId(request.getRelatedEntityId());

        when(userRepository.findById(senderId))
                .thenReturn(Optional.of(sender));

        when(userRepository.findById(receiverId))
                .thenReturn(Optional.of(receiver));

        when(repository.save(any(Message.class)))
                .thenReturn(message);

        MessageResponseDto response =
                service.createMessage(request);

        assertNotNull(response);

        assertEquals(
                "Hello",
                response.getMessageText());

        verify(repository)
                .save(any(Message.class));
    }

    @Test
    void createMessage_WhenSenderNotFound_ShouldThrowException() {

        UUID senderId = UUID.randomUUID();

        CreateMessageRequestDto request =
                new CreateMessageRequestDto();

        request.setSenderId(senderId);

        when(userRepository.findById(senderId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createMessage(request));
    }

    @Test
    void createMessage_WhenReceiverNotFound_ShouldThrowException() {

        UUID senderId = UUID.randomUUID();
        UUID receiverId = UUID.randomUUID();

        CreateMessageRequestDto request =
                new CreateMessageRequestDto();

        request.setSenderId(senderId);
        request.setReceiverId(receiverId);

        User sender = new User();
        sender.setUserId(senderId);

        when(userRepository.findById(senderId))
                .thenReturn(Optional.of(sender));

        when(userRepository.findById(receiverId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createMessage(request));
    }

    @Test
    void getMessageById_ShouldReturnResponse() {

        UUID messageId = UUID.randomUUID();

        User sender = new User();
        sender.setUserId(UUID.randomUUID());
        sender.setFullName("Sender");

        User receiver = new User();
        receiver.setUserId(UUID.randomUUID());
        receiver.setFullName("Receiver");

        Message message = new Message();

        message.setMessageId(messageId);
        message.setSender(sender);
        message.setReceiver(receiver);

        when(repository.findById(messageId))
                .thenReturn(Optional.of(message));

        MessageResponseDto response =
                service.getMessageById(messageId);

        assertNotNull(response);

        assertEquals(
                messageId,
                response.getMessageId());
    }

    @Test
    void getMessageById_WhenNotFound_ShouldThrowException() {

        UUID messageId = UUID.randomUUID();

        when(repository.findById(messageId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getMessageById(messageId));
    }

    @Test
    void updateMessage_ShouldUpdateText() {

        UUID messageId = UUID.randomUUID();

        User sender = new User();
        sender.setUserId(UUID.randomUUID());

        User receiver = new User();
        receiver.setUserId(UUID.randomUUID());

        Message message = new Message();

        message.setMessageId(messageId);
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setMessageText("Old Message");

        UpdateMessageRequestDto request =
                new UpdateMessageRequestDto();

        request.setMessageText("New Message");

        when(repository.findById(messageId))
                .thenReturn(Optional.of(message));

        when(repository.save(any(Message.class)))
                .thenReturn(message);

        MessageResponseDto response =
                service.updateMessage(
                        messageId,
                        request);

        assertEquals(
                "New Message",
                response.getMessageText());
    }

    @Test
    void updateMessage_WhenNotFound_ShouldThrowException() {

        UUID messageId = UUID.randomUUID();

        UpdateMessageRequestDto request =
                new UpdateMessageRequestDto();

        when(repository.findById(messageId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.updateMessage(
                        messageId,
                        request));
    }

    @Test
    void deleteMessage_ShouldCallRepository() {

        UUID messageId = UUID.randomUUID();

        when(repository.existsById(messageId))
                .thenReturn(true);

        service.deleteMessage(messageId);

        verify(repository)
                .deleteById(messageId);
    }

    @Test
    void deleteMessage_WhenNotFound_ShouldThrowException() {

        UUID messageId = UUID.randomUUID();

        when(repository.existsById(messageId))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteMessage(messageId));
    }

    @Test
    void getAllMessages_ShouldReturnList() {

        User sender = new User();
        sender.setUserId(UUID.randomUUID());
        sender.setFullName("Sender");

        User receiver = new User();
        receiver.setUserId(UUID.randomUUID());
        receiver.setFullName("Receiver");

        Message message = new Message();

        message.setMessageId(UUID.randomUUID());
        message.setSender(sender);
        message.setReceiver(receiver);

        when(repository.findAll())
                .thenReturn(List.of(message));

        List<MessageResponseDto> result =
                service.getAllMessages();

        assertEquals(
                1,
                result.size());
    }
}