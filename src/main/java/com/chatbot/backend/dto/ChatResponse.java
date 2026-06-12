package com.chatbot.backend.dto;

import java.time.LocalDateTime;

public record ChatResponse(
        Long id,
        String conversationId,
        String userMessage,
        String aiResponse,
        LocalDateTime createdAt) {
}
