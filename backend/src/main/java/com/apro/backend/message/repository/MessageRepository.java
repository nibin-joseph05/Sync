package com.apro.backend.message.repository;

import com.apro.backend.message.entity.Message;
import com.apro.backend.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    @Query("""
        SELECT m FROM Message m
        WHERE
        (m.sender = :user1 AND m.recipient = :user2)
        OR
        (m.sender = :user2 AND m.recipient = :user1)
        ORDER BY m.createdAt ASC
    """)
    List<Message> findConversation(
            @Param("user1") User user1,
            @Param("user2") User user2
    );

    List<Message> findByRecipientAndSenderAndIsReadFalse(
            User recipient,
            User sender
    );

    int countByRecipientAndSenderAndIsReadFalse(
            User recipient,
            User sender
    );
}