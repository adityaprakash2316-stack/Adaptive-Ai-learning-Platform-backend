package com.smart.tutor.service.feature;

import java.util.List;

/**
 * Result of FeatureValidator running against a normalized feature map.
 *
 * {@code valid} is true only when there are zero issues. {@code
 * qualityScore} is a softer signal than {@code valid} -- it degrades
 * gracefully (1.0 = perfect, down towards 0.0 as issues accumulate)
 * rather than being a strict pass/fail, so FeatureStore can still persist
 * a vector with a low quality score instead of silently dropping it. A
 * production training pipeline can then filter on qualityScore rather
 * than depend on validation having thrown.
 */
public record FeatureValidationResult(
        boolean valid,
        List<String> issues,
        double qualityScore
) {
}
