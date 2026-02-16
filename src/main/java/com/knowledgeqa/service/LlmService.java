package com.knowledgeqa.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Calls OpenAI Chat Completions API to generate natural, ChatGPT-style answers
 * from the retrieved document context. If no API key is set, returns null and
 * the app falls back to excerpt-based answers.
 */
@Service
public class LlmService {

    private static final String CHAT_URL = "https://api.openai.com/v1/chat/completions";

    private final RestTemplate restTemplate;
    private final String apiKey;
    private final String model;

    public LlmService(RestTemplate restTemplate,
                      @Value("${openai.api-key:}") String apiKey,
                      @Value("${openai.model:gpt-4o-mini}") String model) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey != null ? apiKey.trim() : "";
        this.model = model != null ? model : "gpt-4o-mini";
    }

    public boolean isConfigured() {
        return !apiKey.isEmpty();
    }

    /**
     * Generate a natural language answer from the given context and question.
     * Returns null if no API key or on error (caller should fall back to excerpts).
     */
    public String generateAnswer(String context, String question) {
        if (!isConfigured() || context == null || question == null) return null;

        String systemPrompt = "You are a helpful assistant. Answer the user's question using ONLY the information from the provided document context. "
                + "Be concise and natural, like ChatGPT. If the context does not contain enough information to answer, say so clearly. "
                + "Do not make up information or use knowledge outside the context.";

        String userContent = "Context from the user's documents:\n\n" + context + "\n\n---\n\nQuestion: " + question;

        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userContent)
                ),
                "max_tokens", 1024
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    CHAT_URL,
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            );
            if (response.getBody() == null) return null;
            List<?> choices = (List<?>) response.getBody().get("choices");
            if (choices == null || choices.isEmpty()) return null;
            Map<?, ?> first = (Map<?, ?>) choices.get(0);
            Map<?, ?> message = (Map<?, ?>) first.get("message");
            if (message == null) return null;
            Object content = message.get("content");
            return content != null ? content.toString().trim() : null;
        } catch (Exception e) {
            return null;
        }
    }
}
