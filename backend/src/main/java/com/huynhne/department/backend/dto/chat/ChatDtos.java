package com.huynhne.department.backend.dto.chat;

import java.time.Instant;
import java.util.UUID;

import com.huynhne.department.backend.domain.MessageType;
import com.huynhne.department.backend.domain.SenderType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class ChatDtos {

    private ChatDtos() {
    }

    public record ConversationResponse(
        UUID id,
        UUID tenantId,
        UUID adminId,
        String topic,
        Boolean active,
        Instant updatedAt
    ) {
    }

    public record MessageResponse(
        UUID id,
        UUID conversationId,
        UUID senderUserId,
        SenderType senderType,
        MessageType messageType,
        String content,
        String attachmentUrl,
        Instant createdAt
    ) {
    }

    public record SendMessageRequest(
        @NotBlank String content,
        @NotNull MessageType messageType,
        String attachmentUrl
    ) {
    }

    public record SignalMessage(
        UUID conversationId,
        UUID senderUserId,
        UUID targetUserId,
        String action,
        String payload
    ) {
    }

    public record SignalRequest(
        UUID targetUserId,
        @NotBlank String action,
        String payload
    ) {
    }
}
