package com.smart.tutor.service.voice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

/**
 * Real implementation of the TTS stage NoOpTextToSpeechService's javadoc
 * describes -- Groq's Orpheus TTS endpoint, same account as GroqClient/
 * GroqSpeechToTextService. Marked @Primary over the NoOp bean.
 *
 * NOTE: Groq deprecated playai-tts / playai-tts-arabic (announced
 * 2025-12-23) in favor of the Orpheus models from Canopy Labs; requests
 * against playai-tts now fail with a 400. canopylabs/orpheus-v1-english is
 * the direct English-language replacement - see
 * https://console.groq.com/docs/changelog and
 * https://console.groq.com/docs/deprecations for the migration notice.
 */
@Component
@Primary
public class GroqTextToSpeechService implements TextToSpeechService {

    private static final Logger log = LoggerFactory.getLogger(GroqTextToSpeechService.class);

    private final WebClient webClient;

    @Value("${groq.api.key}")
    private String apiKey;

    public GroqTextToSpeechService(WebClient.Builder webClientBuilder) {
        // Default WebClient buffer limit is 256KB, which a full WAV reply
        // routinely exceeds (uncompressed 16-bit PCM audio adds up fast even
        // for a few seconds of speech). Without this, Spring throws
        // DataBufferLimitException on an otherwise-successful 200 OK
        // response instead of returning the audio bytes.
        this.webClient = webClientBuilder
                .baseUrl("https://api.groq.com/openai/v1")
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024)) // 10MB
                .build();
    }

    // Orpheus enforces a hard 200-character limit per request (see
    // https://console.groq.com/docs/text-to-speech/orpheus) - longer input
    // returns a 400, which is exactly what was happening here whenever the
    // tutor's full reply (routinely several sentences) was passed straight
    // through unmodified.
    private static final int ORPHEUS_MAX_CHARS = 200;

    @Override
    public byte[] synthesize(String text, String voiceId) {
        // Orpheus English voices: autumn, diana, hannah, austin, daniel, troy.
        // "Fritz-PlayAI" was a playai-tts voice name and no longer resolves
        // to anything valid on the Orpheus model - default to "hannah".
        String voice = (voiceId == null || voiceId.isBlank()
                || voiceId.equals("default") || voiceId.equals("Fritz-PlayAI"))
                ? "hannah" : voiceId;

        String truncated = truncateForOrpheus(text);
        log.info("Groq TTS request: model=canopylabs/orpheus-v1-english voice={} inputLength={} input={}",
                voice, truncated.length(), truncated);

        return webClient.post()
                .uri("/audio/speech")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .bodyValue(Map.of(
                        "model", "canopylabs/orpheus-v1-english",
                        "input", truncated,
                        "voice", voice,
                        "response_format", "wav"
                ))
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(), resp ->
                        resp.bodyToMono(String.class).defaultIfEmpty("<empty body>").map(body -> {
                            log.error("Groq TTS error {}: {}", resp.statusCode(), body);
                            return new IllegalStateException("Groq TTS " + resp.statusCode() + ": " + body);
                        }))
                .bodyToMono(byte[].class)
                .block();
    }

    /**
     * Cuts text down to Orpheus's 200-char limit at the last complete
     * sentence that fits, so the spoken reply doesn't end mid-word. Falls
     * back to a hard cut (with an ellipsis) if there's no sentence boundary
     * within the limit at all - e.g. one very long unbroken sentence.
     *
     * NOTE: this only makes the *voice* reply shorter; the full text reply
     * shown in the chat thread is untouched, since that comes from
     * TutoringTurnResult.getAiMessage() directly, not through this service.
     */
    private String truncateForOrpheus(String text) {
        if (text == null) return "";
        String trimmed = text.trim();
        if (trimmed.length() <= ORPHEUS_MAX_CHARS) return trimmed;

        String window = trimmed.substring(0, ORPHEUS_MAX_CHARS);
        int lastBoundary = Math.max(
                Math.max(window.lastIndexOf(". "), window.lastIndexOf("! ")),
                window.lastIndexOf("? "));

        if (lastBoundary > 0) {
            return window.substring(0, lastBoundary + 1).trim();
        }

        // No sentence boundary in the first 200 chars - hard cut, leaving
        // room for an ellipsis so it doesn't stop mid-word abruptly.
        int hardCut = Math.min(ORPHEUS_MAX_CHARS - 3, window.length());
        int lastSpace = window.substring(0, hardCut).lastIndexOf(' ');
        String cut = lastSpace > 0 ? window.substring(0, lastSpace) : window.substring(0, hardCut);
        return cut.trim() + "...";
    }
}