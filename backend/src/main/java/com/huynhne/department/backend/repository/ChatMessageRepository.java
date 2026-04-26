package com.huynhne.department.backend.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.huynhne.department.backend.domain.ChatMessage;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    List<ChatMessage> findTop100ByConversationIdOrderByCreatedAtAsc(UUID conversationId);
}
