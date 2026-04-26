package com.huynhne.department.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.huynhne.department.backend.domain.ChatConversation;

public interface ChatConversationRepository extends JpaRepository<ChatConversation, UUID> {

    List<ChatConversation> findAllByTenantIdOrderByUpdatedAtDesc(UUID tenantId);

    List<ChatConversation> findAllByOrderByUpdatedAtDesc();

    Optional<ChatConversation> findFirstByTenantId(UUID tenantId);
}
