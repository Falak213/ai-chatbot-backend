package com.chatbot.backend.service;

import java.util.List;

import com.chatbot.backend.dto.ChatRequest;
import com.chatbot.backend.dto.ChatResponse;
import com.chatbot.backend.dto.ConversationSummaryResponse;

public interface ChatService {

    ChatResponse createChat(ChatRequest request);

    List<ChatResponse> getConversation(String conversationId);

    List<ConversationSummaryResponse> getConversationSummaries(boolean archived);

    void deleteConversation(String conversationId);

    ConversationSummaryResponse setPinned(String conversationId, boolean pinned);

    ConversationSummaryResponse setArchived(String conversationId, boolean archived);
}
