package com.smart.tutor.knowledgegap;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

@Component
public class KnowledgeGapMetrics {

    private final LongAdder totalReportsGenerated = new LongAdder();
    private final DoubleAdder severitySum = new DoubleAdder();
    private final DoubleAdder confidenceSum = new DoubleAdder();
    private final LongAdder totalMissingConceptsDetected = new LongAdder();
    private final LongAdder totalWeakConceptsDetected = new LongAdder();
    private final LongAdder totalPrerequisiteGapsDetected = new LongAdder();
    private final LongAdder totalMasteryGapsDetected = new LongAdder();
    private final LongAdder totalForgottenConceptsDetected = new LongAdder();
    private final LongAdder totalRevisionNeedsDetected = new LongAdder();

    public void recordReportGenerated(KnowledgeGapProfile profile) {
        totalReportsGenerated.increment();
        severitySum.add(profile.overallSeverity().value());
        confidenceSum.add(profile.overallConfidence().value());
        totalMissingConceptsDetected.add(profile.missingConcepts().size());
        totalWeakConceptsDetected.add(profile.weakConcepts().size());
        totalPrerequisiteGapsDetected.add(profile.prerequisiteGaps().size());
        totalMasteryGapsDetected.add(profile.masteryGaps().size());
        totalForgottenConceptsDetected.add(profile.forgottenConcepts().size());
        totalRevisionNeedsDetected.add(profile.revisionNeeds().size());
    }

    public Snapshot snapshot() {
        long total = totalReportsGenerated.sum();
        return new Snapshot(
                total,
                total == 0 ? 0.0 : severitySum.sum() / total,
                total == 0 ? 0.0 : confidenceSum.sum() / total,
                totalMissingConceptsDetected.sum(),
                totalWeakConceptsDetected.sum(),
                totalPrerequisiteGapsDetected.sum(),
                totalMasteryGapsDetected.sum(),
                totalForgottenConceptsDetected.sum(),
                totalRevisionNeedsDetected.sum());
    }

    public record Snapshot(long totalReportsGenerated, double averageSeverity, double averageConfidence,
                            long totalMissingConceptsDetected, long totalWeakConceptsDetected,
                            long totalPrerequisiteGapsDetected, long totalMasteryGapsDetected,
                            long totalForgottenConceptsDetected, long totalRevisionNeedsDetected) {
    }
}
