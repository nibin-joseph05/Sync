package com.apro.backend.message.service;

import com.apro.backend.message.dto.response.MessageDto;
import com.apro.backend.message.entity.Message;
import com.apro.backend.message.dto.request.SendMessageRequest;
import com.apro.backend.message.repository.MessageRepository;
import com.apro.backend.user.entity.User;
import com.apro.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public List<MessageDto> getConversation(
            UUID currentUserId,
            UUID otherUserId
    ) {

        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        User otherUser = userRepository.findById(otherUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return messageRepository.findConversation(currentUser, otherUser)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    public void markAsRead(
            UUID currentUserId,
            UUID otherUserId
    ) {

        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        User otherUser = userRepository.findById(otherUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Message> unreadMessages =
                messageRepository.findByRecipientAndSenderAndIsReadFalse(
                        currentUser,
                        otherUser
                );

        unreadMessages.forEach(message -> message.setIsRead(true));

        messageRepository.saveAll(unreadMessages);
    }

    public MessageDto saveMessage(UUID senderId, SendMessageRequest request) {

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        User recipient = userRepository.findById(request.getRecipientId())
                .orElseThrow(() -> new RuntimeException("Recipient not found"));

        Message message = Message.builder()
                .sender(sender)
                .recipient(recipient)
                .content(request.getContent())
                .isRead(false)
                .build();

        Message savedMessage = messageRepository.save(message);

        return mapToDto(savedMessage);
    }

    private MessageDto mapToDto(Message message) {

        return MessageDto.builder()
                .id(message.getId())
                .senderId(message.getSender().getId())
                .recipientId(message.getRecipient().getId())
                .content(message.getContent())
                .isRead(message.getIsRead())
                .createdAt(message.getCreatedAt())
                .build();
    }
}