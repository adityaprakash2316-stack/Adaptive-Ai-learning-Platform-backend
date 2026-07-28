package com.smart.tutor.insights;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.learningpath.LearningPathResult;
import com.smart.tutor.model.AnalyticsHistory;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.recommendation.RecommendationResult;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Learning Insights Engine.
 *
 * <p>Everything the Insights Engine needs for one student, gathered in a single pass by {@link
 * InsightsService#buildContext(Long)}. This is deliberately a read-only bag of what already
 * exists elsewhere -- {@code LearningAnalyticsService} (mastery/engagement/accuracy/velocity/
 * trends), {@code GoalLearningPathService} (goals + progress), {@code RecommendationService}
 * (next-step recommendations), {@code PersonalizationService} (learning-style profile), and the
 * raw {@code StudentConceptMastery} rows plus prior {@code AnalyticsHistory} snapshots used for
 * time-based/skill-growth comparisons. No field here is computed by this package; every analyzer
 * in {@code com.smart.tutor.insights} only reads and re-presents these six upstream results.
 */
public record InsightsContext(
        Long studentId,
        LearningAnalyticsReport analyticsReport,
        LearningPathResult learningPathResult,
        RecommendationResult recommendationResult,
        PersonalizationProfile personalizationProfile,
        List<StudentConceptMastery> conceptMasteries,
        Map<Long, String> conceptNamesById,
        Map<Long, String> conceptSubjectsById,
        List<AnalyticsHistory> historicalSnapshots) {

    public InsightsContext {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(analyticsReport, "analyticsReport");
        Objects.requireNonNull(learningPathResult, "learningPathResult");
        Objects.requireNonNull(recommendationResult, "recommendationResult");
        Objects.requireNonNull(personalizationProfile, "personalizationProfile");
        conceptMasteries = conceptMasteries == null ? List.of() : List.copyOf(conceptMasteries);
        conceptNamesById = conceptNamesById == null ? Map.of() : Map.copyOf(conceptNamesById);
        conceptSubjectsById = conceptSubjectsById == null ? Map.of() : Map.copyOf(conceptSubjectsById);
        historicalSnapshots = historicalSnapshots == null ? List.of() : List.copyOf(historicalSnapshots);
    }
}
