package com.apro.backend.websocket.controller;

import com.apro.backend.message.dto.response.MessageDto;
import com.apro.backend.message.dto.request.SendMessageRequest;
import com.apro.backend.message.dto.request.TypingStatusRequest;
import com.apro.backend.message.service.MessageService;
import com.apro.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

        private final MessageService messageService;
        private final SimpMessagingTemplate messagingTemplate;

        @MessageMapping("/chat.send")
        public void sendPrivateMessage(
                        @Payload SendMessageRequest request,
                        Authentication authentication) {
                System.out.println("=== DEBUG AUTHENTICATION ===");
                System.out.println("Authentication class: "
                                + (authentication != null ? authentication.getClass().getName() : "null"));
                System.out.println(
                                "Principal class: " + (authentication != null && authentication.getPrincipal() != null
                                                ? authentication.getPrincipal().getClass().getName()
                                                : "null"));
                System.out.println("Principal toString: "
                                + (authentication != null ? authentication.getPrincipal() : "null"));

                CustomUserDetails userDetails = null;
                if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails) {
                        userDetails = (CustomUserDetails) authentication.getPrincipal();
                        System.out.println("User inside CustomUserDetails: " + userDetails.getUser());
                } else {
                        System.err.println("PRINCIPAL IS NOT CustomUserDetails!");
                }

                if (userDetails == null || userDetails.getUser() == null) {
                        System.err.println("Cannot send message: User details or user entity is null!");
                        return;
                }

                MessageDto savedMessage = messageService.saveMessage(
                                userDetails.getUser().getId(),
                                request);

                messagingTemplate.convertAndSendToUser(
                                request.getRecipientId().toString(),
                                "/queue/messages",
                                savedMessage);

                messagingTemplate.convertAndSendToUser(
                                userDetails.getUser().getId().toString(),
                                "/queue/messages",
                                savedMessage);
        }

        @MessageMapping("/chat.typing")
        public void typingStatus(
                        @Payload TypingStatusRequest request,
                        @AuthenticationPrincipal CustomUserDetails userDetails) {

                messagingTemplate.convertAndSendToUser(
                                request.getRecipientId().toString(),
                                "/queue/typing",
                                request);
        }
}