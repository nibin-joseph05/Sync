package com.apro.backend.message.controller;

import com.apro.backend.message.dto.response.MessageDto;
import com.apro.backend.message.service.MessageService;
import com.apro.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping("/{otherUserId}")
    public ResponseEntity<List<MessageDto>> getConversation(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID otherUserId
    ) {

        return ResponseEntity.ok(
                messageService.getConversation(
                        userDetails.getUser().getId(),
                        otherUserId
                )
        );
    }

    @PatchMapping("/{otherUserId}/read")
    public ResponseEntity<Void> markAsRead(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID otherUserId
    ) {

        messageService.markAsRead(
                userDetails.getUser().getId(),
                otherUserId
        );

        return ResponseEntity.ok().build();
    }
}