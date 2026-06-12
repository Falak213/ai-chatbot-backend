package com.chatbot.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "Message is required")
        @Size(max = 4000, message = "Message must be 4000 characters or fewer")
        String message,
        String conversationId) {
}
