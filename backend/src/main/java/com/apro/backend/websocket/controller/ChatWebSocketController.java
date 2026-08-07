package com.apro.backend.websocket.controller;

import com.apro.backend.message.dto.response.MessageDto;
import com.apro.backend.message.dto.request.SendMessageRequest;
import com.apro.backend.message.dto.request.TypingStatusRequest;
import com.apro.backend.message.service.MessageService;
import com.apro.backend.security.CustomUserDetails;
import com.apro.backend.user.entity.User;
import com.apro.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

import java.util.Optional;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;

    @MessageMapping("/chat.send")
    public void sendPrivateMessage(
            @Payload SendMessageRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {

        MessageDto savedMessage = messageService.saveMessage(
                userDetails.getUser().getId(),
                request
        );

        String recipientUsername = userRepository.findById(request.getRecipientId())
                .map(User::getUsername)
                .orElse(null);

        if (recipientUsername != null) {
            messagingTemplate.convertAndSendToUser(
                    recipientUsername,
                    "/queue/messages",
                    savedMessage
            );
        }

        messagingTemplate.convertAndSendToUser(
                userDetails.getUser().getUsername(),
                "/queue/messages",
                savedMessage
        );
    }

    @MessageMapping("/chat.typing")
    public void typingStatus(
            @Payload TypingStatusRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {

        String recipientUsername = userRepository.findById(request.getRecipientId())
                .map(User::getUsername)
                .orElse(null);

        if (recipientUsername != null) {
            messagingTemplate.convertAndSendToUser(
                    recipientUsername,
                    "/queue/typing",
                    request
            );
        }
    }
}