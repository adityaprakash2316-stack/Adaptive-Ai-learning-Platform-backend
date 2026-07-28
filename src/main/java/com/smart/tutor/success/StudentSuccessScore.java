package com.smart.tutor.success;

import java.time.LocalDateTime;
import java.util.Objects;

public record StudentSuccessScore(double academicSuccess, double learningProgress, double engagement,
                                   double consistency, double completion, double knowledgeGrowth,
                                   double skillMastery, double overallSuccessIndex, LocalDateTime computedAt) {

    public StudentSuccessScore {
        Objects.requireNonNull(computedAt, "computedAt");
    }
}
