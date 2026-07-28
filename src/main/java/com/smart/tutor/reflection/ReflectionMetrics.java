package com.smart.tutor.reflection;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class ReflectionMetrics {

    private final Counter totalReflectionsGenerated;
    private final DistributionSummary reflectionScoreDistribution;
    private final DistributionSummary confidenceDistribution;
    private final Counter totalStrengthsGenerated;
    private final Counter totalWeaknessesGenerated;
    private final Counter totalImprovementOpportunitiesGenerated;
    private final Counter totalInsightsGenerated;

    public ReflectionMetrics(MeterRegistry registry) {
        Objects.requireNonNull(registry, "registry");

        this.totalReflectionsGenerated = Counter.builder("reflection.reports.generated")
                .description("Total number of self reflection reports generated")
                .register(registry);

        this.reflectionScoreDistribution = DistributionSummary.builder("reflection.score")
                .description("Distribution of overall reflection score values")
                .minimumExpectedValue(0.0001)
                .maximumExpectedValue(1.0)
                .register(registry);

        this.confidenceDistribution = DistributionSummary.builder("reflection.confidence")
                .description("Distribution of reflection confidence values")
                .minimumExpectedValue(0.0001)
                .maximumExpectedValue(1.0)
                .register(registry);

        this.totalStrengthsGenerated = Counter.builder("reflection.observations")
                .description("Total number of reflection observations generated, by type")
                .tag("type", "strength")
                .register(registry);

        this.totalWeaknessesGenerated = Counter.builder("reflection.observations")
                .description("Total number of reflection observations generated, by type")
                .tag("type", "weakness")
                .register(registry);

        this.totalImprovementOpportunitiesGenerated = Counter.builder("reflection.observations")
                .description("Total number of reflection observations generated, by type")
                .tag("type", "improvement_opportunity")
                .register(registry);

        this.totalInsightsGenerated = Counter.builder("reflection.insights.generated")
                .description("Total number of reflection insights generated")
                .register(registry);
    }

    public void recordReflectionGenerated(ReflectionReport report) {
        Objects.requireNonNull(report, "report");

        totalReflectionsGenerated.increment();
        reflectionScoreDistribution.record(report.reflectionScore().value());
        confidenceDistribution.record(report.reflectionConfidence().value());
        totalStrengthsGenerated.increment(report.strengths().size());
        totalWeaknessesGenerated.increment(report.weaknesses().size());
        totalImprovementOpportunitiesGenerated.increment(report.improvementOpportunities().size());
        totalInsightsGenerated.increment(report.insights().size());
    }

    public Snapshot snapshot() {
        return new Snapshot(
                (long) totalReflectionsGenerated.count(),
                reflectionScoreDistribution.mean(),
                confidenceDistribution.mean(),
                (long) totalStrengthsGenerated.count(),
                (long) totalWeaknessesGenerated.count(),
                (long) totalImprovementOpportunitiesGenerated.count(),
                (long) totalInsightsGenerated.count());
    }

    public record Snapshot(long totalReflectionsGenerated, double averageReflectionScore,
                            double averageConfidence, long totalStrengthsGenerated, long totalWeaknessesGenerated,
                            long totalImprovementOpportunitiesGenerated, long totalInsightsGenerated) {
    }
}
