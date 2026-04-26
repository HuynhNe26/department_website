package com.huynhne.department.backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.huynhne.department.backend.domain.ChatConversation;
import com.huynhne.department.backend.domain.ChatMessage;
import com.huynhne.department.backend.domain.MessageType;
import com.huynhne.department.backend.domain.RoleType;
import com.huynhne.department.backend.domain.SenderType;
import com.huynhne.department.backend.domain.User;
import com.huynhne.department.backend.dto.chat.ChatDtos;
import com.huynhne.department.backend.exception.AppException;
import com.huynhne.department.backend.mapper.ResponseMapper;
import com.huynhne.department.backend.repository.ChatConversationRepository;
import com.huynhne.department.backend.repository.ChatMessageRepository;

@Service
public class ChatService {

    private final ChatConversationRepository chatConversationRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatService(
        ChatConversationRepository chatConversationRepository,
        ChatMessageRepository chatMessageRepository,
        SimpMessagingTemplate messagingTemplate
    ) {
        this.chatConversationRepository = chatConversationRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional(readOnly = true)
    public List<ChatDtos.ConversationResponse> conversations(User currentUser) {
        List<ChatConversation> conversations = currentUser.getRole() == RoleType.ADMIN || currentUser.getRole() == RoleType.SECURITY_ANALYST
            ? chatConversationRepository.findAllByOrderByUpdatedAtDesc()
            : chatConversationRepository.findAllByTenantIdOrderByUpdatedAtDesc(currentUser.getId());
        return conversations.stream().map(ResponseMapper::toConversation).toList();
    }

    @Transactional(readOnly = true)
    public List<ChatDtos.MessageResponse> messages(UUID conversationId, User currentUser) {
        ChatConversation conversation = requireAccessibleConversation(conversationId, currentUser);
        return chatMessageRepository.findTop100ByConversationIdOrderByCreatedAtAsc(conversation.getId()).stream()
            .map(ResponseMapper::toMessage)
            .toList();
    }

    @Transactional
    public ChatDtos.MessageResponse sendMessage(UUID conversationId, User sender, ChatDtos.SendMessageRequest request) {
        ChatConversation conversation = requireAccessibleConversation(conversationId, sender);
        if (conversation.getAdmin() == null && sender.getRole() != RoleType.TENANT) {
            conversation.setAdmin(sender);
        }
        ChatMessage message = ChatMessage.builder()
            .conversation(conversation)
            .senderUser(sender)
            .senderType(sender.getRole() == RoleType.TENANT ? SenderType.USER : SenderType.ADMIN)
            .messageType(request.messageType())
            .content(request.content())
            .attachmentUrl(request.attachmentUrl())
            .build();
        ChatMessage savedMessage = chatMessageRepository.save(message);
        chatConversationRepository.save(conversation);
        ChatDtos.MessageResponse payload = ResponseMapper.toMessage(savedMessage);
        messagingTemplate.convertAndSend("/topic/conversations/" + conversationId, payload);
        return payload;
    }

    @Transactional
    public ChatDtos.SignalMessage broadcastSignal(UUID conversationId, User sender, ChatDtos.SignalRequest request) {
        ChatConversation conversation = requireAccessibleConversation(conversationId, sender);
        ChatDtos.SignalMessage signal = new ChatDtos.SignalMessage(
            conversationId,
            sender.getId(),
            request.targetUserId(),
            request.action(),
            request.payload()
        );
        messagingTemplate.convertAndSend("/topic/calls/" + conversationId, signal);
        return signal;
    }

    @Transactional
    public ChatDtos.MessageResponse appendAiMessage(User user, String answer) {
        ChatConversation conversation = chatConversationRepository.findFirstByTenantId(user.getId())
            .orElseGet(() -> chatConversationRepository.save(ChatConversation.builder()
                .tenant(user)
                .topic("Ho tro quan tri vien")
                .active(true)
                .build()));
        ChatMessage message = ChatMessage.builder()
            .conversation(conversation)
            .senderType(SenderType.AI_AGENT)
            .messageType(MessageType.SYSTEM)
            .content(answer)
            .build();
        ChatMessage savedMessage = chatMessageRepository.save(message);
        ChatDtos.MessageResponse payload = ResponseMapper.toMessage(savedMessage);
        messagingTemplate.convertAndSend("/topic/conversations/" + conversation.getId(), payload);
        return payload;
    }

    private ChatConversation requireAccessibleConversation(UUID conversationId, User currentUser) {
        ChatConversation conversation = chatConversationRepository.findById(conversationId)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy cuộc hội thoại"));
        boolean isAdmin = currentUser.getRole() == RoleType.ADMIN || currentUser.getRole() == RoleType.SECURITY_ANALYST;
        if (!isAdmin && !conversation.getTenant().getId().equals(currentUser.getId())) {
            throw new AppException(HttpStatus.FORBIDDEN, "Bạn không có quyền truy cập hội thoại này");
        }
        return conversation;
    }
}
