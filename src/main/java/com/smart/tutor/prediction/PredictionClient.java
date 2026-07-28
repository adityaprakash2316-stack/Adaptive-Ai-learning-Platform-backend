package com.smart.tutor.prediction;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.Map;

/**
 * Prediction Client (Phase 3, Chapter 7).
 *
 * Thin REST wrapper around the Python ml-engine's FastAPI server
 * (api/server.py, api/routes.py) -- same role and shape as
 * service/GroqClient.java for the Groq API: owns the HTTP mechanics
 * (timeout, retry, error translation) and nothing else. Never makes a
 * decision about what to do with a prediction -- that's
 * PredictionService's job, one layer up.
 *
 * Timeout + retry (chapter brief requirement): a fixed per-call
 * timeout via `.timeout(Duration)`, and a small number of retries with
 * exponential backoff via Reactor's `Retry.backoff` -- applied only to
 * 5xx/network failures, never to 4xx (see `shouldRetry` below), since
 * retrying a validation failure (bad feature vector) would just get
 * the same 400 again.
 */
@Component
public class PredictionClient {

    private final WebClient webClient;
    private final int maxRetries;
    private final Duration timeout;
    private final Duration retryBackoff;

    public PredictionClient(WebClient.Builder webClientBuilder,
                             @Value("${ml.prediction.base-url:http://localhost:8000}") String baseUrl,
                             @Value("${ml.prediction.timeout-ms:5000}") long timeoutMs,
                             @Value("${ml.prediction.max-retries:2}") int maxRetries,
                             @Value("${ml.prediction.retry-backoff-ms:200}") long retryBackoffMs) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.timeout = Duration.ofMillis(timeoutMs);
        this.maxRetries = maxRetries;
        this.retryBackoff = Duration.ofMillis(retryBackoffMs);
    }

    /** POST /api/v1/predict. Throws PredictionClientException (never a
     * raw WebClient exception) on failure, so PredictionService only
     * ever needs to catch one exception type regardless of whether the
     * failure was a timeout, a connection refusal, or a non-2xx
     * response. */
    public PredictionResponse predict(PredictionRequest request) {
        try {
            return webClient.post()
                    .uri("/api/v1/predict")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(PredictionResponse.class)
                    .timeout(timeout)
                    .retryWhen(retrySpec())
                    .block();
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().is4xxClientError()) {
                throw new PredictionClientException(
                        "Prediction request rejected by ml-engine (" + e.getStatusCode() + "): " + e.getResponseBodyAsString(), e);
            }
            throw new PredictionClientException(
                    "Prediction request failed (" + e.getStatusCode() + ") after retries: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            throw new PredictionClientException("Prediction request failed: " + e.getMessage(), e);
        }
    }

    /** GET /api/v1/health. No retry -- a health check's whole point is
     * to report the current state right now; retrying would delay and
     * distort that answer rather than improve it. */
    public JsonNode health() {
        try {
            return webClient.get()
                    .uri("/api/v1/health")
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(timeout)
                    .block();
        } catch (Exception e) {
            throw new PredictionClientException("Health check failed: " + e.getMessage(), e);
        }
    }

    /** GET /api/v1/model/info. */
    public JsonNode modelInfo() {
        try {
            return webClient.get()
                    .uri("/api/v1/model/info")
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(timeout)
                    .retryWhen(retrySpec())
                    .block();
        } catch (Exception e) {
            throw new PredictionClientException("Model info request failed: " + e.getMessage(), e);
        }
    }

    private Retry retrySpec() {
        return Retry.backoff(maxRetries, retryBackoff)
                .filter(this::shouldRetry);
    }

    /** Only retry on 5xx/network-level failures -- a 4xx means the
     * request itself was rejected (bad input), and retrying an
     * unchanged bad request would just fail the same way again while
     * adding latency and load. */
    private boolean shouldRetry(Throwable throwable) {
        if (throwable instanceof WebClientResponseException responseException) {
            return responseException.getStatusCode().is5xxServerError();
        }
        return true; // timeouts, connection failures, etc.
    }

    public static class PredictionClientException extends RuntimeException {
        public PredictionClientException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
