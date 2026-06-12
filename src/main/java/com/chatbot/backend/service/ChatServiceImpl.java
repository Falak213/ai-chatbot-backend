package com.chatbot.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chatbot.backend.dto.ChatRequest;
import com.chatbot.backend.dto.ChatResponse;
import com.chatbot.backend.dto.ConversationSummaryResponse;
import com.chatbot.backend.exception.ConversationNotFoundException;
import com.chatbot.backend.model.ChatMessage;
import com.chatbot.backend.model.Conversation;
import com.chatbot.backend.repository.ChatMessageRepository;
import com.chatbot.backend.repository.ConversationRepository;

@Service
public class ChatServiceImpl implements ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final ConversationRepository conversationRepository;
    private final OpenAiService openAiService;

    public ChatServiceImpl(
            ChatMessageRepository chatMessageRepository,
            ConversationRepository conversationRepository,
            OpenAiService openAiService) {
        this.chatMessageRepository = chatMessageRepository;
        this.conversationRepository = conversationRepository;
        this.openAiService = openAiService;
    }

    @Override
    @Transactional
    public ChatResponse createChat(ChatRequest request) {
        boolean isNewConversation = request.conversationId() == null || request.conversationId().isBlank();
        String conversationId = isNewConversation ? UUID.randomUUID().toString() : request.conversationId();

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseGet(() -> createConversation(conversationId, request.message()));

        if (conversation.isArchived()) {
            conversation.setArchived(false);
        }

        List<ChatMessage> history = chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
        String aiResponse = openAiService.generateResponse(request.message(), history);

        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setConversationId(conversationId);
        chatMessage.setUserMessage(request.message());
        chatMessage.setAiResponse(aiResponse);

        ChatMessage saved = chatMessageRepository.save(chatMessage);

        conversation.setUpdatedAt(saved.getCreatedAt());
        conversationRepository.save(conversation);

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatResponse> getConversation(String conversationId) {
        requireConversation(conversationId);
        return chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConversationSummaryResponse> getConversationSummaries(boolean archived) {
        return conversationRepository.findByArchivedOrderByPinnedDescUpdatedAtDesc(archived)
                .stream()
                .map(this::toSummary)
                .toList();
    }

    @Override
    @Transactional
    public void deleteConversation(String conversationId) {
        if (!conversationRepository.existsById(conversationId)) {
            return;
        }
        chatMessageRepository.deleteByConversationId(conversationId);
        conversationRepository.deleteById(conversationId);
    }

    @Override
    @Transactional
    public ConversationSummaryResponse setPinned(String conversationId, boolean pinned) {
        Conversation conversation = requireConversation(conversationId);
        conversation.setPinned(pinned);
        return toSummary(conversationRepository.save(conversation));
    }

    @Override
    @Transactional
    public ConversationSummaryResponse setArchived(String conversationId, boolean archived) {
        Conversation conversation = requireConversation(conversationId);
        conversation.setArchived(archived);
        if (archived) {
            conversation.setPinned(false);
        }
        return toSummary(conversationRepository.save(conversation));
    }

    private Conversation createConversation(String conversationId, String firstMessage) {
        Conversation conversation = new Conversation();
        conversation.setId(conversationId);
        conversation.setTitle(buildTitle(firstMessage));
        conversation.setPinned(false);
        conversation.setArchived(false);
        LocalDateTime now = LocalDateTime.now();
        conversation.setCreatedAt(now);
        conversation.setUpdatedAt(now);
        return conversationRepository.save(conversation);
    }

    private Conversation requireConversation(String conversationId) {
        return conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ConversationNotFoundException(conversationId));
    }

    private ChatResponse toResponse(ChatMessage message) {
        return new ChatResponse(
                message.getId(),
                message.getConversationId(),
                message.getUserMessage(),
                message.getAiResponse(),
                message.getCreatedAt());
    }

    private ConversationSummaryResponse toSummary(Conversation conversation) {
        return new ConversationSummaryResponse(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getUpdatedAt(),
                conversation.isPinned(),
                conversation.isArchived());
    }

    private String buildTitle(String message) {
        String normalized = message.replaceAll("\\s+", " ").trim();
        return normalized.length() <= 44 ? normalized : normalized.substring(0, 44) + "...";
    }
}
