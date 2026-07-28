package com.smart.tutor.service.feature;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Feature Normalizer (Phase 2, Priority 5 -- pipeline stage 2/3).
 *
 * Takes the raw map FeatureCalculator produced and maps every value into
 * roughly [0.0, 1.0]. Fields that are already a 0-1 score (quizScore,
 * verificationScore, masteryScore, confidenceScore, shortcutProbability,
 * transferQuestionScore) are just clamped in case of a bad upstream
 * value; the rest are divided by a heuristic v1 ceiling (documented
 * inline) and then clamped. A null input becomes 0.0 -- "not applicable"
 * and "measured as zero" are indistinguishable to a numeric model, and
 * FeatureCalculator already preserved the null-vs-zero distinction for
 * anything upstream that still cares.
 */
@Component
public class FeatureNormalizer {

    // Heuristic v1 normalization ceilings -- values above these still clamp to 1.0.
    private static final double MAX_ATTEMPT_COUNT = 10.0;
    private static final double MAX_HINT_LEVEL = 5.0;
    private static final double MAX_TIME_SPENT_SECONDS = 1800.0; // 30 minutes
    private static final double MAX_REASONING_LENGTH = 500.0; // characters
    private static final double MAX_RESPONSE_TIME_MS = 60_000.0; // 1 minute

    private static final Map<String, Double> CEILINGS = Map.of(
            "attemptCount", MAX_ATTEMPT_COUNT,
            "hintLevel", MAX_HINT_LEVEL,
            "timeSpentSeconds", MAX_TIME_SPENT_SECONDS,
            "reasoningLength", MAX_REASONING_LENGTH,
            "responseTimeMs", MAX_RESPONSE_TIME_MS
    );

    public Map<String, Double> normalize(Map<String, Double> raw) {
        Map<String, Double> normalized = new LinkedHashMap<>();
        for (Map.Entry<String, Double> entry : raw.entrySet()) {
            String key = entry.getKey();
            Double value = entry.getValue();
            if (value == null) {
                normalized.put(key, 0.0);
                continue;
            }
            Double ceiling = CEILINGS.get(key);
            normalized.put(key, ceiling != null ? clamp(value / ceiling) : clamp(value));
        }
        return normalized;
    }

    private double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
