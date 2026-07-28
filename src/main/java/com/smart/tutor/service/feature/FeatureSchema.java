package com.smart.tutor.service.feature;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Feature Schema (Phase 2, Priority 2).
 *
 * Static reference for every feature FeatureCalculator produces: name,
 * human-readable meaning, and the normalized range every value is
 * expected to fall in after FeatureNormalizer runs. This is deliberately
 * a plain static class, not an entity or a database table -- the schema
 * is a code-level contract (matches FeatureCalculator's fields 1:1), not
 * data that changes per student or per row.
 *
 * Two consumers:
 *  - FeatureValidator: checks an incoming feature map has exactly these
 *    keys and that every value sits in the declared range.
 *  - Frontend / API: FeatureController exposes this list so a dashboard
 *    can label a chart axis without hardcoding feature names twice.
 *
 * SCHEMA_VERSION bumps whenever a feature is added, removed, or
 * renamed -- FeatureStore rows and DatasetMetadata both stamp this value
 * so a future training pipeline can tell whether two exported datasets
 * are actually comparable.
 */
public final class FeatureSchema {

    public static final String SCHEMA_VERSION = "v1";

    /** One row of the schema: a feature's name, meaning, and valid range. */
    public record FeatureDefinition(String name, String description, double min, double max) {
    }

    private static final List<FeatureDefinition> DEFINITIONS = List.of(
            new FeatureDefinition("attemptCount", "Attempts made on the current step, normalized against a ceiling of 10", 0.0, 1.0),
            new FeatureDefinition("hintLevel", "Hint depth requested, normalized against a ceiling of 5", 0.0, 1.0),
            new FeatureDefinition("quizScore", "Quiz correctness score, already 0-1", 0.0, 1.0),
            new FeatureDefinition("verificationScore", "AI confidence in the verification turn, already 0-1", 0.0, 1.0),
            new FeatureDefinition("masteryScore", "Snapshot of concept mastery at the moment of the interaction", 0.0, 1.0),
            new FeatureDefinition("timeSpentSeconds", "Time spent on the turn, normalized against a ceiling of 1800s", 0.0, 1.0),
            new FeatureDefinition("reasoningLength", "Length of the AI's response text, normalized against a ceiling of 500 chars", 0.0, 1.0),
            new FeatureDefinition("confidenceScore", "The AI agent's own confidence for the interaction", 0.0, 1.0),
            new FeatureDefinition("shortcutProbability", "Estimated probability the student is shortcutting/cheating", 0.0, 1.0),
            new FeatureDefinition("transferQuestionScore", "Score on the transfer-question verification probe, where applicable", 0.0, 1.0),
            new FeatureDefinition("responseTimeMs", "Student response latency, normalized against a ceiling of 60,000ms", 0.0, 1.0)
    );

    private static final Set<String> KEYS = DEFINITIONS.stream()
            .map(FeatureDefinition::name)
            .collect(Collectors.toUnmodifiableSet());

    private FeatureSchema() {}

    /** Ordered, immutable list of every feature this schema defines. */
    public static List<FeatureDefinition> definitions() {
        return DEFINITIONS;
    }

    /** Immutable set of valid feature keys, for fast membership checks in FeatureValidator. */
    public static Set<String> keys() {
        return KEYS;
    }

    public static int featureCount() {
        return DEFINITIONS.size();
    }

    public static boolean isKnownKey(String key) {
        return KEYS.contains(key);
    }
}
