package com.smart.tutor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.smart.tutor.model.TutorImageCache;
import com.smart.tutor.repository.TutorImageCacheRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

/**
 * Resolves a short visual-search phrase (AiTutorResponse#imageQuery, set by
 * the LLM -- see hint_verification_system.md's "imageQuery" field) into an
 * actual, embeddable educational image.
 *
 * Deliberately keyless: uses the public Wikimedia Commons search API rather
 * than a paid stock-photo API, so this works out of the box with no new
 * secret to provision, and Commons content is specifically curated/licensed
 * for reuse (unlike a general web image search). Every result carries a
 * source page (imageAttributionUrl) so the frontend can credit it.
 *
 * Reliability layers, in order:
 *   1. Cache (TutorImageCacheRepository) -- exact-phrase results are reused
 *      across every student/session that asks for the same visual, since the
 *      LLM's phrasing (not the concept id) is what determines the result.
 *   2. Cooldown -- a 429 from Commons parks all lookups for a few minutes
 *      instead of hammering it turn after turn.
 *   3. Retry + fallback query -- one retry on transient failure, then one
 *      more attempt with a shortened query if the full phrase returns
 *      nothing (Commons' search can be picky about longer phrases).
 *
 * Best-effort only at every layer: any failure returns null rather than
 * throwing, so a flaky image lookup never breaks a student's tutoring turn
 * -- the text hint always ships regardless.
 */
@Component
public class ImageLookupService {

    private static final Logger log = LoggerFactory.getLogger(ImageLookupService.class);
    private static final String USER_AGENT = "AdaptiveAiLearningPlatform/1.0 (educational tutoring app; contact: support@example.com)";
    private static final Duration RATE_LIMIT_COOLDOWN = Duration.ofMinutes(2);

    private final WebClient webClient;
    private final TutorImageCacheRepository cacheRepository;

    private volatile Instant cooldownUntil = Instant.EPOCH;

    public ImageLookupService(WebClient.Builder webClientBuilder, TutorImageCacheRepository cacheRepository) {
        this.webClient = webClientBuilder
                .baseUrl("https://commons.wikimedia.org")
                .defaultHeader("User-Agent", USER_AGENT)
                .build();
        this.cacheRepository = cacheRepository;
    }

    public record ImageResult(String imageUrl, String alt, String attributionUrl) {}

    public ImageResult find(String query) {
        if (query == null || query.isBlank()) {
            return null;
        }

        String cacheKey = normalize(query);
        Optional<TutorImageCache> cached = safeCacheLookup(cacheKey);
        if (cached.isPresent()) {
            TutorImageCache c = cached.get();
            return new ImageResult(c.getImageUrl(), c.getAlt(), c.getAttributionUrl());
        }

        if (Instant.now().isBefore(cooldownUntil)) {
            log.debug("Skipping image lookup for '{}' - cooling down until {}", query, cooldownUntil);
            return null;
        }

        ImageResult result = attemptLookup(query);
        if (result == null) {
            String fallback = shortenQuery(query);
            if (!fallback.equals(query)) {
                result = attemptLookup(fallback);
            }
        }

        if (result != null) {
            cacheResult(cacheKey, result);
        }
        return result;
    }

    /** One search call, with a single retry on transient (non-429) failure. */
    private ImageResult attemptLookup(String query) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                JsonNode response = webClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/w/api.php")
                                .queryParam("action", "query")
                                .queryParam("generator", "search")
                                .queryParam("gsrnamespace", "6") // File: namespace only
                                .queryParam("gsrsearch", "filetype:bitmap " + query)
                                .queryParam("gsrlimit", "5")
                                .queryParam("prop", "imageinfo")
                                .queryParam("iiprop", "url|extmetadata")
                                .queryParam("iiurlwidth", "900")
                                .queryParam("format", "json")
                                .build())
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .timeout(Duration.ofSeconds(4))
                        .block();

                return firstUsableResult(response); // valid (possibly empty) response - no point retrying the same query
            } catch (WebClientResponseException ex) {
                if (ex.getStatusCode().value() == 429) {
                    cooldownUntil = Instant.now().plus(RATE_LIMIT_COOLDOWN);
                    log.warn("Wikimedia Commons rate-limited us; pausing image lookups for {}", RATE_LIMIT_COOLDOWN);
                    return null;
                }
                log.warn("Image lookup attempt {} failed for '{}': {}", attempt, query, ex.getMessage());
            } catch (Exception ex) {
                log.warn("Image lookup attempt {} failed for '{}': {}", attempt, query, ex.getMessage());
            }
        }
        return null;
    }

    /** Collapses a multi-word phrase to its first two words for a broader retry (e.g. "right triangle labeled sides" -> "right triangle"). */
    private String shortenQuery(String query) {
        String[] words = query.trim().split("\\s+");
        if (words.length <= 2) return query;
        return String.join(" ", Arrays.copyOfRange(words, 0, 2));
    }

    private String normalize(String query) {
        String normalized = query.trim().toLowerCase().replaceAll("\\s+", " ");
        return normalized.length() > 300 ? normalized.substring(0, 300) : normalized;
    }

    private Optional<TutorImageCache> safeCacheLookup(String key) {
        try {
            return cacheRepository.findById(key);
        } catch (Exception ex) {
            log.warn("Image cache lookup failed for '{}': {}", key, ex.getMessage());
            return Optional.empty();
        }
    }

    private void cacheResult(String key, ImageResult result) {
        try {
            TutorImageCache entry = new TutorImageCache();
            entry.setQueryKey(key);
            entry.setImageUrl(result.imageUrl());
            entry.setAlt(result.alt());
            entry.setAttributionUrl(result.attributionUrl());
            entry.setCachedAt(LocalDateTime.now());
            cacheRepository.save(entry);
        } catch (Exception ex) {
            // Caching is an optimization, not a requirement - never let it break the turn.
            log.warn("Failed to cache image result for '{}': {}", key, ex.getMessage());
        }
    }

    private ImageResult firstUsableResult(JsonNode response) {
        if (response == null) return null;
        JsonNode pages = response.path("query").path("pages");
        if (!pages.isObject()) return null;

        Iterator<Map.Entry<String, JsonNode>> fields = pages.fields();
        while (fields.hasNext()) {
            JsonNode page = fields.next().getValue();
            JsonNode info = page.path("imageinfo");
            if (!info.isArray() || info.isEmpty()) continue;

            JsonNode first = info.get(0);
            String thumbUrl = first.path("thumburl").asText(null);
            String fullUrl = first.path("url").asText(null);
            String descriptionUrl = first.path("descriptionurl").asText(null);
            String imageUrl = thumbUrl != null ? thumbUrl : fullUrl;
            if (imageUrl == null) continue;

            String title = page.path("title").asText("").replaceFirst("^File:", "").replaceFirst("\\.[a-zA-Z0-9]+$", "");
            return new ImageResult(imageUrl, title.isBlank() ? "Reference image" : title, descriptionUrl);
        }
        return null;
    }
}