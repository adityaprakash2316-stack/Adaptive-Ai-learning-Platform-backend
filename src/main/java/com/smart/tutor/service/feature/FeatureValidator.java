package com.smart.tutor.service.feature;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Feature Validator (Phase 2, Priority 5 -- pipeline stage 3/3).
 *
 * Checks a normalized feature map against {@link FeatureSchema} for three
 * kinds of problems: missing schema keys, unexpected extra keys, and
 * NaN/Infinite/out-of-range values. Never throws -- a bad vector is a
 * fact to report (via {@link FeatureValidationResult}), not an exception
 * to propagate, so a single malformed row can't take down a batch
 * extraction. FeatureStoreService decides what to do with a low-quality
 * result (still persist it, with the low score attached, per the
 * roadmap's "gracefully degrade in production" guidance).
 */
@Component
public class FeatureValidator {

    public FeatureValidationResult validate(Map<String, Double> normalized) {
        List<String> issues = new ArrayList<>();

        for (String schemaKey : FeatureSchema.keys()) {
            if (!normalized.containsKey(schemaKey)) {
                issues.add("Missing feature: " + schemaKey);
            }
        }

        for (String key : normalized.keySet()) {
            if (!FeatureSchema.isKnownKey(key)) {
                issues.add("Unknown feature not in schema: " + key);
            }
        }

        int badValueCount = 0;
        for (Map.Entry<String, Double> entry : normalized.entrySet()) {
            Double value = entry.getValue();
            if (value == null || value.isNaN() || value.isInfinite()) {
                issues.add("Non-finite value for " + entry.getKey());
                badValueCount++;
            } else if (value < 0.0 || value > 1.0) {
                issues.add("Out-of-range value for " + entry.getKey() + ": " + value);
                badValueCount++;
            }
        }

        double qualityScore = computeQualityScore(normalized.size(), issues.size(), badValueCount);
        return new FeatureValidationResult(issues.isEmpty(), issues, qualityScore);
    }

    /**
     * 1.0 minus a penalty per issue, weighted slightly heavier for bad
     * values (NaN/out-of-range) than for structural issues (missing/extra
     * keys), floored at 0.0. Heuristic v1, same spirit as the
     * normalization ceilings in FeatureNormalizer -- documented rather
     * than derived.
     */
    private double computeQualityScore(int featureCount, int issueCount, int badValueCount) {
        if (issueCount == 0) return 1.0;
        int structuralIssues = issueCount - badValueCount;
        double denominator = Math.max(1, featureCount);
        double penalty = (badValueCount * 1.5 + structuralIssues * 1.0) / denominator;
        return Math.max(0.0, 1.0 - penalty);
    }
}
