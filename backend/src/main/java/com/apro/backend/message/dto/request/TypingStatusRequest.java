package com.apro.backend.message.dto.request;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TypingStatusRequest {

    private UUID recipientId;

    private boolean typing;

}