package com.huynhne.department.backend.dto.ai;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

public final class AiDtos {

    private AiDtos() {
    }

    public record AskRequest(
        @NotBlank String question
    ) {
    }

    public record AskResponse(
        String answer,
        List<String> references,
        Instant generatedAt
    ) {
    }

    public record AgentPayload(
        UUID userId,
        String question
    ) {
    }

    public record AgentResponse(
        String answer,
        List<String> references
    ) {
    }
}
