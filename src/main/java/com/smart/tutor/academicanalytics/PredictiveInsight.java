package com.smart.tutor.academicanalytics;

import java.util.List;
import java.util.Objects;

public record PredictiveInsight(double currentAverageMastery, double projectedAverageMasteryIn30Days,
                                 double projectionSlopePerWeek, List<Long> predictedAtRiskStudentIds,
                                 String methodology) {

    public PredictiveInsight {
        predictedAtRiskStudentIds = predictedAtRiskStudentIds == null ? List.of() : List.copyOf(predictedAtRiskStudentIds);
        Objects.requireNonNull(methodology, "methodology");
    }
}
