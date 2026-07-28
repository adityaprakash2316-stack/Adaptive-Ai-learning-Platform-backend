package com.smart.tutor.service.feature;

import java.util.Map;

/**
 * Feature Vector (Phase 2, Chapter 5 prep).
 *
 * The numeric-only counterpart to a StudentBehavior row: no entity
 * references, no strings that aren't already categorical codes, every
 * value normalized to roughly 0.0-1.0 so a future model doesn't need to
 * know anything about JPA, Students, or Sessions. FeatureExtractorService
 * is the only thing that creates these.
 *
 * {@code features} is insertion-ordered (LinkedHashMap) and keyed by the
 * feature names documented in {@link FeatureSchema}, so a consumer can
 * rely on iteration order matching the documented schema.
 *
 * {@code qualityScore} is FeatureValidator's verdict on this exact
 * vector (1.0 = clean, degrading towards 0.0 as issues accumulate) --
 * carried alongside the vector itself so FeatureStore can persist it
 * without re-running validation.
 */
public record FeatureVector(
        Long studentId,
        Long behaviorId,
        Map<String, Double> features,
        double qualityScore
) {
}
