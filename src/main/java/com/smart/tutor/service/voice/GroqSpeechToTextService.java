package com.smart.tutor.service.voice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

/**
 * Real implementation of the STT stage NoOpSpeechToTextService's javadoc
 * describes -- Groq's own Whisper endpoint, reusing the same account/API key
 * GroqClient already talks to for chat completions (no second provider to
 * configure). Marked @Primary so Spring wires this over NoOpSpeechToTextService
 * without needing to delete the NoOp bean (it stays as a harmless fallback
 * description of the contract).
 */
@Component
@Primary
public class GroqSpeechToTextService implements SpeechToTextService {

    private final WebClient webClient;

    @Value("${groq.api.key}")
    private String apiKey;

    public GroqSpeechToTextService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://api.groq.com/openai/v1").build();
    }

    @Override
    public String transcribe(byte[] audioBytes, String mimeType) {
        String extension = extensionFor(mimeType);

        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("file", new ByteArrayResource(audioBytes) {
            @Override
            public String getFilename() { return "audio." + extension; }
        });
        form.add("model", "whisper-large-v3");
        form.add("response_format", "json");

        Map<?, ?> response = webClient.post()
                .uri("/audio/transcriptions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(org.springframework.web.reactive.function.BodyInserters.fromMultipartData(form))
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (response == null || response.get("text") == null) {
            throw new IllegalStateException("Groq transcription returned no text");
        }
        return response.get("text").toString().trim();
    }

    private String extensionFor(String mimeType) {
        if (mimeType == null) return "webm";
        if (mimeType.contains("wav")) return "wav";
        if (mimeType.contains("mp3") || mimeType.contains("mpeg")) return "mp3";
        if (mimeType.contains("ogg")) return "ogg";
        return "webm"; // MediaRecorder's default in-browser format
    }
}