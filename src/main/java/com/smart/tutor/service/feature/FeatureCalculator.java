package com.smart.tutor.service.feature;

import com.smart.tutor.model.StudentBehavior;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Feature Calculator (Phase 2, Priority 5 -- pipeline stage 1/3).
 *
 * Pulls raw numeric values out of a StudentBehavior row. Deliberately
 * does no normalization or clamping -- that is FeatureNormalizer's job.
 * Nulls pass through as null rather than being coerced to 0 here, so
 * FeatureNormalizer (and FeatureValidator, transitively) can tell the
 * difference between "field was missing" and "field was genuinely zero".
 *
 * Keys here must exactly match {@link FeatureSchema#keys()} -- this is
 * the class that owns the schema's field list in practice, FeatureSchema
 * just documents it.
 */
@Component
public class FeatureCalculator {

    public Map<String, Double> calculate(StudentBehavior behavior) {
        Map<String, Double> raw = new LinkedHashMap<>();
        raw.put("attemptCount", toDouble(behavior.getAttemptCount()));
        raw.put("hintLevel", toDouble(behavior.getHintLevel()));
        raw.put("quizScore", behavior.getQuizScore());
        raw.put("verificationScore", behavior.getVerificationScore());
        raw.put("masteryScore", behavior.getMasteryScore());
        raw.put("timeSpentSeconds", toDouble(behavior.getTimeSpentSeconds()));
        raw.put("reasoningLength", toDouble(behavior.getReasoningLength()));
        raw.put("confidenceScore", behavior.getConfidenceScore());
        raw.put("shortcutProbability", behavior.getShortcutProbability());
        raw.put("transferQuestionScore", behavior.getTransferQuestionScore());
        raw.put("responseTimeMs", toDouble(behavior.getResponseTime()));
        return raw;
    }

    private Double toDouble(Integer value) {
        return value == null ? null : value.doubleValue();
    }

    private Double toDouble(Long value) {
        return value == null ? null : value.doubleValue();
    }
}
