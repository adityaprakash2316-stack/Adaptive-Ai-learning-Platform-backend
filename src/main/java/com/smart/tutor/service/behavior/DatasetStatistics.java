package com.smart.tutor.service.behavior;

import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.service.feature.FeatureVector;

import java.util.List;

/**
 * Dataset Statistics (Phase 2, Priority 4 support type).
 *
 * A lightweight quality summary computed at export time -- deliberately
 * simpler than a full {@code FeatureQualityReport} (that's Optional
 * Improvement #8 in the roadmap, not built here): just enough for
 * DatasetMetadata to answer "is this export usable" without a separate
 * report step.
 */
public record DatasetStatistics(
        int recordCount,
        int thinRecordCount, // rows with no outcome signal at all (see DatasetExportService.publishExportEvents)
        double averageQualityScore,
        int lowQualityVectorCount // vectors with qualityScore < 0.8
) {

    public static DatasetStatistics compute(List<StudentBehavior> rows, List<FeatureVector> vectors) {
        int thinRecordCount = (int) rows.stream()
                .filter(b -> b.getQuizScore() == null && b.getVerificationScore() == null && b.getTransferQuestionScore() == null)
                .count();

        double qualitySum = vectors.stream().mapToDouble(FeatureVector::qualityScore).sum();
        double averageQuality = vectors.isEmpty() ? 0.0 : qualitySum / vectors.size();

        int lowQualityCount = (int) vectors.stream().filter(v -> v.qualityScore() < 0.8).count();

        return new DatasetStatistics(rows.size(), thinRecordCount, averageQuality, lowQualityCount);
    }
}
