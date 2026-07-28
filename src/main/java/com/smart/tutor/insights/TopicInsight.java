package com.smart.tutor.insights;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Learning Insights Engine.
 *
 * <p>One concept's mastery snapshot from the student's point of view, shared by {@link
 * WeakTopicAnalyzer}, {@link StrongTopicAnalyzer} and {@link ConceptMasteryAnalyzer}. Built
 * directly from {@code StudentConceptMastery} rows joined with {@code Concept} names -- this
 * package never recomputes a mastery score itself, it only classifies and presents the score
 * {@code StudentConceptMastery}/{@code LearningAnalyticsResult#conceptMastery()} already hold.
 */
public record TopicInsight(Long conceptId, String conceptName, String subject, double masteryScore,
                            int attempts, LocalDateTime lastPracticed, MasteryLevel level) {

    public TopicInsight {
        Objects.requireNonNull(conceptName, "conceptName");
        Objects.requireNonNull(level, "level");
        masteryScore = Math.max(0.0, Math.min(1.0, masteryScore));
    }

    /** Shared mastery banding used across the Insights Engine so a "weak" or "strong" topic
     *  means the same thing on every endpoint (report, dashboard, export). */
    public enum MasteryLevel {
        NOT_STARTED, WEAK, DEVELOPING, PROFICIENT, MASTERED;

        public static MasteryLevel fromScore(double score, int attempts) {
            if (attempts <= 0) {
                return NOT_STARTED;
            }
            if (score < 0.4) {
                return WEAK;
            }
            if (score < 0.7) {
                return DEVELOPING;
            }
            if (score < 0.9) {
                return PROFICIENT;
            }
            return MASTERED;
        }
    }
}
