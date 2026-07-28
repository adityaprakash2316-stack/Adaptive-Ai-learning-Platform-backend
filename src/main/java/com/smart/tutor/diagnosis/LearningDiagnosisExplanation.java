package com.smart.tutor.diagnosis;

import com.smart.tutor.decisioncontext.DecisionReason;

import java.util.List;

/**
 * Learning Diagnosis Explanation (Chapter 9C -- Learning Diagnosis Engine).
 *
 * The itemized "why" behind a {@link LearningDiagnosisResult} -- one
 * entry per notable signal {@link LearningDiagnosisFactory} raised
 * while assembling the diagnosis (e.g. "source ReasoningResult was not
 * reliable," "retention defaulted because no memory context existed,"
 * "weak foundation combined with declining momentum"). Reuses {@link
 * DecisionReason} (code + message + severity) rather than inventing a
 * near-duplicate type, the same choice {@code ReasoningExplanation}
 * makes in Chapter 9B -- keeps this package's "reason" shape consistent
 * with every earlier chapter's for anything downstream that already
 * knows how to render a DecisionReason.
 *
 * Kept separate from {@link LearningDiagnosisSummary} on purpose: the
 * summary is what a teacher glances at, this is the itemized trail an
 * auditor or Chapter 9D would walk through to see exactly which signals
 * drove which classification.
 */
public record LearningDiagnosisExplanation(List<DecisionReason> findings) {
    public static LearningDiagnosisExplanation of(List<DecisionReason> findings) {
        return new LearningDiagnosisExplanation(List.copyOf(findings));
    }
    public static LearningDiagnosisExplanation empty() {
        return new LearningDiagnosisExplanation(List.of());
    }
}
