package com.apro.backend.message.dto.response;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {

    private UUID senderId;

    private String senderUsername;

    private String message;

    private int unreadCount;

}