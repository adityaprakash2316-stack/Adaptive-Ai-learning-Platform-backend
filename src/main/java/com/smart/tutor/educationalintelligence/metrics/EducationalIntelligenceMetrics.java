package com.smart.tutor.educationalintelligence.metrics;

import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class EducationalIntelligenceMetrics {

    private final Counter totalProfilesBuilt;
    private final DistributionSummary educationalScoreDistribution;
    private final DistributionSummary confidenceCompletenessDistribution;
    private final Counter totalProfilesCreated;
    private final Counter totalProfilesUpdated;

    public EducationalIntelligenceMetrics(MeterRegistry registry) {
        Objects.requireNonNull(registry, "registry");

        this.totalProfilesBuilt = Counter.builder("educationalintelligence.profiles.built")
                .description("Total number of educational intelligence profiles built")
                .register(registry);

        this.educationalScoreDistribution = DistributionSummary.builder("educationalintelligence.score")
                .description("Distribution of overall educational score values")
                .minimumExpectedValue(0.0001)
                .maximumExpectedValue(1.0)
                .register(registry);

        this.confidenceCompletenessDistribution =
                DistributionSummary.builder("educationalintelligence.confidence_completeness")
                        .description("Distribution of confidence completeness ratios across built profiles")
                        .minimumExpectedValue(0.0001)
                        .maximumExpectedValue(1.0)
                        .register(registry);

        this.totalProfilesCreated = Counter.builder("educationalintelligence.profiles.lifecycle")
                .description("Total number of educational intelligence profile lifecycle events, by type")
                .tag("type", "created")
                .register(registry);

        this.totalProfilesUpdated = Counter.builder("educationalintelligence.profiles.lifecycle")
                .description("Total number of educational intelligence profile lifecycle events, by type")
                .tag("type", "updated")
                .register(registry);
    }

    public void recordProfileBuilt(EducationalIntelligenceProfile profile, boolean firstForStudent) {
        Objects.requireNonNull(profile, "profile");

        totalProfilesBuilt.increment();
        educationalScoreDistribution.record(profile.educationalScore().value());
        confidenceCompletenessDistribution.record(profile.metadata().confidenceCompletenessRatio());

        if (firstForStudent) {
            totalProfilesCreated.increment();
        } else {
            totalProfilesUpdated.increment();
        }
    }

    public Snapshot snapshot() {
        return new Snapshot(
                (long) totalProfilesBuilt.count(),
                educationalScoreDistribution.mean(),
                confidenceCompletenessDistribution.mean(),
                (long) totalProfilesCreated.count(),
                (long) totalProfilesUpdated.count());
    }

    public record Snapshot(long totalProfilesBuilt, double averageEducationalScore,
                            double averageConfidenceCompleteness, long totalProfilesCreated,
                            long totalProfilesUpdated) {
    }
}
