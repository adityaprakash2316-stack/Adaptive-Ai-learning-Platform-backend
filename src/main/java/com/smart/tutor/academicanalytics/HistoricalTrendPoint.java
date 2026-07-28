package com.smart.tutor.academicanalytics;

import java.time.LocalDate;
import java.util.Objects;

public record HistoricalTrendPoint(LocalDate weekStarting, int sampleSize, double averageMastery,
                                    double averageEngagement, double averageAccuracy) {

    public HistoricalTrendPoint {
        Objects.requireNonNull(weekStarting, "weekStarting");
    }
}
