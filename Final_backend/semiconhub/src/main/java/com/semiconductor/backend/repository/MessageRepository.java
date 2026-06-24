package com.semiconductor.backend.repository;


import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.semiconductor.backend.entity.Message;

public interface MessageRepository
        extends JpaRepository<Message, UUID> {
	
	List<Message> findByRelatedEntityTypeAndRelatedEntityId(
	        String relatedEntityType,
	        UUID relatedEntityId);
	
	List<Message> findBySender_UserIdAndReceiver_UserId(
            UUID senderId,
            UUID receiverId);

	@Query("""
			SELECT m
			FROM Message m
			WHERE
			(m.sender.userId = :user1
			 AND m.receiver.userId = :user2)
			OR
			(m.sender.userId = :user2
			 AND m.receiver.userId = :user1)
			ORDER BY m.sentAt
			""")
			List<Message> findConversation(
			        UUID user1,
			        UUID user2);

	Page<Message> findBySender_UserIdOrReceiver_UserId(
	        UUID senderId,
	        UUID receiverId,
	        Pageable pageable);

	boolean existsBySender_UserIdAndReceiver_UserIdOrSender_UserIdAndReceiver_UserId(
	        UUID senderId,
	        UUID receiverId,
	        UUID reverseSenderId,
	        UUID reverseReceiverId);
}

