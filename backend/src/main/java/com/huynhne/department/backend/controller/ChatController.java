package com.huynhne.department.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.huynhne.department.backend.dto.chat.ChatDtos;
import com.huynhne.department.backend.security.CurrentUserService;
import com.huynhne.department.backend.service.ChatService;

import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final CurrentUserService currentUserService;

    public ChatController(ChatService chatService, CurrentUserService currentUserService) {
        this.chatService = chatService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/conversations")
    public List<ChatDtos.ConversationResponse> conversations() {
        return chatService.conversations(currentUserService.requireCurrentUserEntity());
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public List<ChatDtos.MessageResponse> messages(@PathVariable UUID conversationId) {
        return chatService.messages(conversationId, currentUserService.requireCurrentUserEntity());
    }

    @PostMapping("/conversations/{conversationId}/messages")
    public ChatDtos.MessageResponse sendMessage(
        @PathVariable UUID conversationId,
        @Valid @RequestBody ChatDtos.SendMessageRequest request
    ) {
        return chatService.sendMessage(conversationId, currentUserService.requireCurrentUserEntity(), request);
    }

    @PostMapping("/conversations/{conversationId}/signals")
    public ChatDtos.SignalMessage sendSignal(
        @PathVariable UUID conversationId,
        @Valid @RequestBody ChatDtos.SignalRequest request
    ) {
        return chatService.broadcastSignal(conversationId, currentUserService.requireCurrentUserEntity(), request);
    }
}
