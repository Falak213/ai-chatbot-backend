package com.chatbot.backend.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.chatbot.backend.exception.OpenAiServiceException;
import com.chatbot.backend.model.ChatMessage;

@Service
public class OpenAiService {

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public OpenAiService(
            @Value("${openai.api.url}") String apiUrl,
            @Value("${openai.api.key}") String apiKey,
            @Value("${openai.model}") String model) {
        this.apiKey = apiKey;
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .requestFactory(requestFactory())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public String generateResponse(String userMessage, List<ChatMessage> history) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new OpenAiServiceException("OPENAI_API_KEY is not configured on the backend.");
        }

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of(
                "role", "system",
                "content", "You are a helpful, concise AI assistant inside a saved chat application."));

        for (ChatMessage message : history) {
            messages.add(Map.of("role", "user", "content", message.getUserMessage()));
            messages.add(Map.of("role", "assistant", "content", message.getAiResponse()));
        }
        messages.add(Map.of("role", "user", "content", userMessage));

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", messages,
                "temperature", 0.7);

        try {
            OpenAiChatResponse response = restClient.post()
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .body(requestBody)
                    .retrieve()
                    .body(OpenAiChatResponse.class);

            if (response == null || response.choices() == null || response.choices().isEmpty()) {
                throw new OpenAiServiceException("OpenAI returned an empty response.");
            }

            String content = response.choices().get(0).message().content();
            if (content == null || content.isBlank()) {
                throw new OpenAiServiceException("OpenAI returned a blank response.");
            }
            return content.trim();
        } catch (RestClientResponseException exception) {
            throw new OpenAiServiceException(
                    "OpenAI API error " + exception.getStatusCode().value() + ": " + exception.getResponseBodyAsString(),
                    exception);
        } catch (ResourceAccessException exception) {
            throw new OpenAiServiceException(
                    "Could not reach OpenAI. Check internet/VPN/proxy/firewall settings. Details: " + exception.getMessage(),
                    exception);
        } catch (OpenAiServiceException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new OpenAiServiceException("OpenAI request failed: " + exception.getMessage(), exception);
        }
    }

    private SimpleClientHttpRequestFactory requestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(30_000);
        factory.setReadTimeout(60_000);
        return factory;
    }

    public record OpenAiChatResponse(List<Choice> choices) {
    }

    public record Choice(OpenAiMessage message) {
    }

    public record OpenAiMessage(String role, String content) {
    }
}
