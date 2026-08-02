package com.smart.tutor.service.voice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

/**
 * Real implementation of the TTS stage NoOpTextToSpeechService's javadoc
 * describes -- Groq's PlayAI TTS endpoint, same account as GroqClient/
 * GroqSpeechToTextService. Marked @Primary over the NoOp bean.
 */
@Component
@Primary
public class GroqTextToSpeechService implements TextToSpeechService {

    private final WebClient webClient;

    @Value("${groq.api.key}")
    private String apiKey;

    public GroqTextToSpeechService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://api.groq.com/openai/v1").build();
    }

    @Override
    public byte[] synthesize(String text, String voiceId) {
        String voice = (voiceId == null || voiceId.isBlank() || voiceId.equals("default"))
                ? "Fritz-PlayAI" : voiceId;

        return webClient.post()
                .uri("/audio/speech")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .bodyValue(Map.of(
                        "model", "playai-tts",
                        "input", text,
                        "voice", voice,
                        "response_format", "wav"
                ))
                .retrieve()
                .bodyToMono(byte[].class)
                .block();
    }
}