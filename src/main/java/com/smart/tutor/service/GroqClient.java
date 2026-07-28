package com.smart.tutor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.dto.AiTutorResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

/**
 * Thin wrapper around the Groq API (OpenAI-compatible /chat/completions).
 * Responsible ONLY for: sending the prompt, getting text back, parsing it
 * into the AiTutorResponse contract, and retrying once on malformed JSON.
 * It never makes decisions about session state -- that stays in TutoringService.
 */
@Component
public class GroqClient implements LlmGateway {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.model:llama-3.3-70b-versatile}")
    private String model;

    public GroqClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("https://api.groq.com/openai/v1")
                .build();
    }

    @Override
    public AiTutorResponse getStructuredTutorResponse(String systemPrompt, String userPrompt) {
        AiTutorResponse fallback = new AiTutorResponse();
        fallback.setHint("Let's slow down -- can you tell me, in your own words, what you think the first step is?");
        fallback.setNextState("ACTIVE");
        fallback.setConfidence(0.0);
        return getStructuredResponse(systemPrompt, userPrompt, AiTutorResponse.class, fallback);
    }

    /**
     * Generic structured-output call, reusable by any agent (hint, verification,
     * quiz generator, interview generator, ...). Retries once with a stricter
     * JSON reminder, then falls back to the caller-supplied default so a bad
     * LLM reply never crashes the request.
     */
    @Override
    public <T> T getStructuredResponse(String systemPrompt, String userPrompt, Class<T> responseType, T fallback) {
        String raw = callGroq(systemPrompt, userPrompt);
        T parsed = tryParse(raw, responseType);
        if (parsed != null) {
            return parsed;
        }
        String retryRaw = callGroq(systemPrompt
                + "\nIMPORTANT: Reply with ONLY valid JSON, no markdown fences, no prose.", userPrompt);
        T retryParsed = tryParse(retryRaw, responseType);
        if (retryParsed != null) {
            return retryParsed;
        }
        return fallback;
    }

    private String callGroq(String systemPrompt, String userPrompt) {
        Map<String, Object> body = Map.of(
                "model", model,
                "temperature", 0.4,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        );

        JsonNode response = webClient.post()
                .uri("/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (response == null) return "";
        return response.path("choices").path(0).path("message").path("content").asText("");
    }

    private <T> T tryParse(String raw, Class<T> responseType) {
        if (raw == null || raw.isBlank()) return null;
        String cleaned = raw.trim()
                .replaceAll("^```json", "")
                .replaceAll("^```", "")
                .replaceAll("```$", "")
                .trim();
        try {
            return objectMapper.readValue(cleaned, responseType);
        } catch (Exception e) {
            return null;
        }
    }
}
