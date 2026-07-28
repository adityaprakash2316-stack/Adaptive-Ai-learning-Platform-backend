package com.smart.tutor.academicanalytics;

import java.util.List;
import java.util.Objects;

public record PerformanceDistribution(List<Bucket> masteryBuckets, double median, double standardDeviation) {

    public PerformanceDistribution {
        masteryBuckets = masteryBuckets == null ? List.of() : List.copyOf(masteryBuckets);
    }

    public record Bucket(String label, double lowerBoundInclusive, double upperBoundExclusive, long count) {
        public Bucket {
            Objects.requireNonNull(label, "label");
        }
    }
}
