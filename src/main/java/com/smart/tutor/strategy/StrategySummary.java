package com.smart.tutor.strategy;
import java.util.List;
/**
 * Strategy Summary (Chapter 9D -- Strategy Selection Engine).
 *
 * "Provides a teacher-friendly explanation." A short headline plus one
 * supporting sentence per notable alternative -- built once by {@link
 * StrategyFactory} from a {@link StrategyRanking} {@link
 * StrategySelector} already computed, so this class contains string
 * templates only, never its own ranking or scoring logic. Kept separate
 * from {@link StrategyExplanation} on purpose, the same split Chapter
 * 9C draws between LearningDiagnosisSummary (what a dashboard shows a
 * teacher at a glance) and LearningDiagnosisExplanation (the itemized
 * "why").
 */
public record StrategySummary(String headline, List<String> highlights) {
    public static StrategySummary of(String headline, List<String> highlights) {
        return new StrategySummary(headline, List.copyOf(highlights));
    }
}
