package com.smart.tutor.analytics;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class LearningAnalyticsAnalyzer {

    private final LearningVelocityAnalyzer velocityAnalyzer;
    private final MasteryProgressAnalyzer masteryAnalyzer;
    private final EngagementAnalyzer engagementAnalyzer;
    private final AccuracyAnalyzer accuracyAnalyzer;
    private final ConfidenceAnalyzer confidenceAnalyzer;
    private final RetentionAnalyzer retentionAnalyzer;

    public LearningAnalyticsAnalyzer(LearningVelocityAnalyzer velocityAnalyzer,
                                      MasteryProgressAnalyzer masteryAnalyzer,
                                      EngagementAnalyzer engagementAnalyzer,
                                      AccuracyAnalyzer accuracyAnalyzer,
                                      ConfidenceAnalyzer confidenceAnalyzer,
                                      RetentionAnalyzer retentionAnalyzer) {
        this.velocityAnalyzer = velocityAnalyzer;
        this.masteryAnalyzer = masteryAnalyzer;
        this.engagementAnalyzer = engagementAnalyzer;
        this.accuracyAnalyzer = accuracyAnalyzer;
        this.confidenceAnalyzer = confidenceAnalyzer;
        this.retentionAnalyzer = retentionAnalyzer;
    }

    public LearningAnalyticsResult analyze(LearningAnalyticsContext context) {
        Objects.requireNonNull(context, "context");

        LearningVelocityAnalyzer.Result velocity = velocityAnalyzer.analyze(context);
        MasteryProgressAnalyzer.Result mastery = masteryAnalyzer.analyze(context);
        EngagementAnalyzer.Result engagement = engagementAnalyzer.analyze(context);
        AccuracyAnalyzer.Result accuracy = accuracyAnalyzer.analyze(context);
        ConfidenceAnalyzer.Result confidence = confidenceAnalyzer.analyze(context);
        RetentionAnalyzer.Result retention = retentionAnalyzer.analyze(context);

        List<LearningAnalyticsInsight> insights = buildInsights(context, mastery, velocity, retention);

        return new LearningAnalyticsResult(velocity, mastery, engagement, accuracy, confidence, retention,
                mastery.conceptMastery(), insights);
    }

    private List<LearningAnalyticsInsight> buildInsights(LearningAnalyticsContext context,
                                                           MasteryProgressAnalyzer.Result mastery,
                                                           LearningVelocityAnalyzer.Result velocity,
                                                           RetentionAnalyzer.Result retention) {
        List<LearningAnalyticsInsight> insights = new ArrayList<>();

        for (String concept : context.strongConcepts()) {
            insights.add(LearningAnalyticsInsight.of(LearningAnalyticsInsight.Type.STRONGEST_TOPIC,
                    concept + " is a consistently strong topic for this student.", concept));
        }
        for (String concept : context.weakConcepts()) {
            insights.add(LearningAnalyticsInsight.of(LearningAnalyticsInsight.Type.WEAKEST_TOPIC,
                    concept + " remains a weak topic for this student.", concept));
        }
        if (velocity.score().band() == LearningAnalyticsScore.Band.HIGH) {
            insights.add(LearningAnalyticsInsight.of(LearningAnalyticsInsight.Type.FASTEST_LEARNING_AREA,
                    "This student is progressing through material faster than average.", null));
        }
        if (velocity.score().band() == LearningAnalyticsScore.Band.LOW) {
            insights.add(LearningAnalyticsInsight.of(LearningAnalyticsInsight.Type.SLOWEST_LEARNING_AREA,
                    "This student is progressing through material slower than average.", null));
        }
        if (mastery.trend().direction() == LearningAnalyticsTrend.Direction.IMPROVING) {
            insights.add(LearningAnalyticsInsight.of(LearningAnalyticsInsight.Type.MOST_IMPROVED_TOPIC,
                    "Concept mastery has improved over the analyzed period.", null));
        }
        if (retention.revisionFrequency() > 0.5) {
            insights.add(LearningAnalyticsInsight.of(LearningAnalyticsInsight.Type.TOPIC_NEEDING_REVISION,
                    "Several weak concepts continue to reappear across sessions and may need revision.", null));
        }
        insights.add(LearningAnalyticsInsight.of(LearningAnalyticsInsight.Type.LONG_TERM_PROGRESS,
                "Overall long-term progress reflects " + context.tutorSessions().size() + " completed sessions.",
                null));
        insights.add(LearningAnalyticsInsight.of(LearningAnalyticsInsight.Type.LEARNING_PATTERN_SUMMARY,
                "Learning pattern is " + patternLabel(mastery, velocity, retention) + " across recent sessions.",
                null));

        return insights;
    }

    private String patternLabel(MasteryProgressAnalyzer.Result mastery, LearningVelocityAnalyzer.Result velocity,
                                 RetentionAnalyzer.Result retention) {
        int highCount = 0;
        int lowCount = 0;
        for (LearningAnalyticsScore.Band band : List.of(mastery.score().band(), velocity.score().band(),
                retention.score().band())) {
            if (band == LearningAnalyticsScore.Band.HIGH) {
                highCount++;
            } else if (band == LearningAnalyticsScore.Band.LOW) {
                lowCount++;
            }
        }
        if (highCount >= 2) {
            return "strong and consistent";
        }
        if (lowCount >= 2) {
            return "inconsistent and in need of support";
        }
        return "steady";
    }
}
