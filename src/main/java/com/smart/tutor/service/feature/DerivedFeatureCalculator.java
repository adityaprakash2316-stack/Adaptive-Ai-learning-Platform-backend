package com.smart.tutor.service.feature;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Derived Feature Calculator (Phase 3, Chapter 7 hardening).
 *
 * Mirrors ml-engine's feature_engineering/FeatureTransformer.py exactly
 * -- same three derived features, same formulas, same epsilon -- so the
 * feature map this codebase sends to POST /api/v1/predict matches what
 * engineered/manifest.json says the trained model actually expects (11
 * base {@link FeatureSchema} features + these 3 derived ones = 14 keys,
 * no more, no less; see PredictionValidator.validate_request() on the
 * Python side for the exact-match check).
 *
 * Deliberately separate from {@link FeatureCalculator}: FeatureCalculator
 * (+ FeatureNormalizer) is the training-time pipeline stage that produces
 * what gets persisted to FeatureStore and exported for dataset builds --
 * those must stay at exactly the 11 raw schema columns, because Python's
 * own FeatureEngineeringService is what adds derived features during
 * training (raw schema -> FeatureTransformer -> FeatureScaler). Adding
 * derived features into FeatureCalculator's output would double up that
 * step and corrupt the training dataset. This class only ever runs on
 * the inference path, immediately before a feature map is sent to the
 * ml-engine for a live prediction.
 *
 * Each derived feature is only computed when its inputs are present --
 * matching Python's {@code .issubset(columns)} guard -- so a caller
 * missing a base feature still gets PredictionValidator's normal
 * "missing required feature(s)" error rather than an NPE here.
 */
@Component
public class DerivedFeatureCalculator {

    // Matches FeatureTransformer.py's _EPSILON exactly -- avoids a
    // divide-by-zero on rows where timeSpentSeconds normalizes to 0.
    private static final double EPSILON = 1e-6;

    /**
     * Returns a new map containing every entry from {@code baseFeatures}
     * plus the derived features whose inputs are available. Never
     * mutates the map passed in.
     */
    public Map<String, Double> withDerivedFeatures(Map<String, Double> baseFeatures) {
        Map<String, Double> enriched = new LinkedHashMap<>(baseFeatures);

        // attemptCount + hintLevel are each "the student needed more
        // help" signals on their own; averaged together they're a
        // single struggle indicator that's less noisy than either
        // alone.
        Double attemptCount = enriched.get("attemptCount");
        Double hintLevel = enriched.get("hintLevel");
        if (attemptCount != null && hintLevel != null) {
            enriched.put("struggleScore", (attemptCount + hintLevel) / 2.0);
        }

        // confidenceScore is the AI agent's own self-reported
        // confidence; verificationScore is an independent check on the
        // same interaction. A large positive gap is a rough
        // overconfidence signal; a large negative gap is the AI
        // under-trusting a turn it actually verified well.
        Double confidenceScore = enriched.get("confidenceScore");
        Double verificationScore = enriched.get("verificationScore");
        if (confidenceScore != null && verificationScore != null) {
            enriched.put("confidenceGap", confidenceScore - verificationScore);
        }

        // Correctness achieved per unit of (normalized) time spent -- a
        // fast correct answer and a slow correct answer both score
        // quizScore=1, but they're different learning signals.
        Double quizScore = enriched.get("quizScore");
        Double timeSpentSeconds = enriched.get("timeSpentSeconds");
        if (quizScore != null && timeSpentSeconds != null) {
            enriched.put("effortEfficiency", quizScore / (timeSpentSeconds + EPSILON));
        }

        return enriched;
    }
}