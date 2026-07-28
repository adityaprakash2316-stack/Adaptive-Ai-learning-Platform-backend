package com.smart.tutor.educationalintelligence.service;

import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSummary;
import com.smart.tutor.educationalintelligence.model.EducationalScore;
import com.smart.tutor.educationalintelligence.model.LearningReadiness;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Builds a single human-readable {@link EducationalIntelligenceSummary} out of the headlines
 * already produced by every upstream engine's own summary object, plus the combined score and
 * readiness. It never invents new insight -- every highlight either restates an upstream headline
 * or restates a value already present on the profile being summarized.
 */
@Component
public class EducationalSummaryBuilder {

    public EducationalIntelligenceSummary build(EducationalIntelligenceContext context, EducationalScore score,
                                                 LearningReadiness readiness) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(score, "score");
        Objects.requireNonNull(readiness, "readiness");

        String headline = "Educational intelligence for student " + context.studentId() + " shows an overall "
                + "educational score of " + String.format("%.3f", score.value()) + " (" + score.band()
                + "), readiness: " + readiness + ".";

        List<String> highlights = new ArrayList<>();
        highlights.add("Learning analytics: " + context.analyticsReport().learningSummary().headline());
        highlights.add("Personalization: " + context.personalizationProfile().profileSummary().headline());
        highlights.add("Knowledge gaps: " + context.knowledgeGapReport().summary().headline());
        highlights.add("Recommendations: " + context.recommendationResult().summary().headline());
        highlights.add("Difficulty adaptation: " + context.difficultyProfile().adaptationSummary().headline());
        highlights.add("Learning path: " + context.learningPathResult().learningSummary().headline());
        highlights.add("Self reflection: " + context.reflectionReport().reflectionSummary().headline());
        highlights.add("Overall educational score band: " + score.band());
        highlights.add("Learning readiness: " + readiness);

        return EducationalIntelligenceSummary.of(headline, highlights);
    }
}
