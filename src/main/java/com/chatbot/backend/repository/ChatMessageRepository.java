package com.chatbot.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.chatbot.backend.model.ChatMessage;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByConversationIdOrderByCreatedAtAsc(String conversationId);

    void deleteByConversationId(String conversationId);

    @Query("select distinct m.conversationId from ChatMessage m")
    List<String> findDistinctConversationIds();

    @Query("""
            select m from ChatMessage m
            where m.createdAt = (
                select max(innerMessage.createdAt)
                from ChatMessage innerMessage
                where innerMessage.conversationId = m.conversationId
            )
            order by m.createdAt desc
            """)
    List<ChatMessage> findLatestMessagePerConversation();
}
