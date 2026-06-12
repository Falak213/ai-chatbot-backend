package com.chatbot.backend.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chatbot.backend.model.ChatMessage;
import com.chatbot.backend.model.Conversation;
import com.chatbot.backend.repository.ChatMessageRepository;
import com.chatbot.backend.repository.ConversationRepository;

@Service
public class ConversationBackfillService {

    private final ChatMessageRepository chatMessageRepository;
    private final ConversationRepository conversationRepository;

    public ConversationBackfillService(
            ChatMessageRepository chatMessageRepository,
            ConversationRepository conversationRepository) {
        this.chatMessageRepository = chatMessageRepository;
        this.conversationRepository = conversationRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void backfillMissingConversations() {
        List<String> conversationIds = chatMessageRepository.findDistinctConversationIds();

        for (String conversationId : conversationIds) {
            if (conversationRepository.existsById(conversationId)) {
                continue;
            }

            List<ChatMessage> messages = chatMessageRepository
                    .findByConversationIdOrderByCreatedAtAsc(conversationId);
            if (messages.isEmpty()) {
                continue;
            }

            ChatMessage latest = messages.get(messages.size() - 1);
            ChatMessage first = messages.get(0);

            Conversation conversation = new Conversation();
            conversation.setId(conversationId);
            conversation.setTitle(buildTitle(first.getUserMessage()));
            conversation.setPinned(false);
            conversation.setArchived(false);
            conversation.setCreatedAt(first.getCreatedAt());
            conversation.setUpdatedAt(latest.getCreatedAt());
            conversationRepository.save(conversation);
        }
    }

    private String buildTitle(String message) {
        String normalized = message.replaceAll("\\s+", " ").trim();
        return normalized.length() <= 44 ? normalized : normalized.substring(0, 44) + "...";
    }
}
