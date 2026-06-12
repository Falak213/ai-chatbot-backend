package com.chatbot.backend.dto;

import java.time.LocalDateTime;

public record ConversationSummaryResponse(
        String conversationId,
        String title,
        LocalDateTime updatedAt,
        boolean pinned,
        boolean archived) {
}
