package com.smart.tutor.diagnosis;
import java.util.List;
/**
 * Learning Diagnosis Summary (Chapter 9C -- Learning Diagnosis Engine).
 *
 * "Teacher-friendly summary." A short headline plus one supporting
 * sentence per major classification in {@link LearningDiagnosisProfile}
 * -- built once by {@link LearningDiagnosisFactory} from a profile
 * {@link LearningDiagnosisAnalyzer} already computed, so this class
 * contains string templates only, never its own classification logic.
 * Kept separate from {@link LearningDiagnosisExplanation} on purpose,
 * the same split Chapter 9B draws between ReasoningSummary (what a
 * dashboard shows a teacher at a glance) and ReasoningExplanation (the
 * itemized "why").
 */
public record LearningDiagnosisSummary(String headline, List<String> highlights) {
    public static LearningDiagnosisSummary of(String headline, List<String> highlights) {
        return new LearningDiagnosisSummary(headline, List.copyOf(highlights));
    }
}
