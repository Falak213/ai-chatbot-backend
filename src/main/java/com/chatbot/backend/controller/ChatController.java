package com.chatbot.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.chatbot.backend.dto.ChatRequest;
import com.chatbot.backend.dto.ChatResponse;
import com.chatbot.backend.dto.ConversationFlagRequest;
import com.chatbot.backend.dto.ConversationSummaryResponse;
import com.chatbot.backend.service.ChatService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return chatService.createChat(request);
    }

    @GetMapping("/conversations")
    public List<ConversationSummaryResponse> getConversations(
            @RequestParam(defaultValue = "false") boolean archived) {
        return chatService.getConversationSummaries(archived);
    }

    @GetMapping("/conversations/{conversationId}")
    public List<ChatResponse> getConversation(@PathVariable String conversationId) {
        return chatService.getConversation(conversationId);
    }

    @DeleteMapping("/conversations/{conversationId}")
    public Map<String, Boolean> deleteConversation(@PathVariable String conversationId) {
        chatService.deleteConversation(conversationId);
        return Map.of("deleted", true);
    }

    @PostMapping("/conversations/{conversationId}/pin")
    public ConversationSummaryResponse pinConversation(
            @PathVariable String conversationId,
            @RequestBody ConversationFlagRequest request) {
        return chatService.setPinned(conversationId, request.value());
    }

    @PostMapping("/conversations/{conversationId}/archive")
    public ConversationSummaryResponse archiveConversation(
            @PathVariable String conversationId,
            @RequestBody ConversationFlagRequest request) {
        return chatService.setArchived(conversationId, request.value());
    }
}
