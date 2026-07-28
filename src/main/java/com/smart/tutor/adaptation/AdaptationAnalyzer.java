package com.smart.tutor.adaptation;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class AdaptationAnalyzer {

    private static final double STRUGGLING_UPPER_BOUND = 0.35;
    private static final double DEVELOPING_UPPER_BOUND = 0.55;
    private static final double PROGRESSING_UPPER_BOUND = 0.7;
    private static final double PROFICIENT_UPPER_BOUND = 0.85;

    public AdaptationProfile analyze(AdaptationContext context) {
        Objects.requireNonNull(context, "context");

        double accuracyValue = context.accuracy().value();
        double engagementValue = context.engagement().value();
        double confidenceValue = context.confidence().value();
        double completionFraction = context.completionFraction();

        double overall = (accuracyValue * 0.35) + (engagementValue * 0.2)
                + (confidenceValue * 0.2) + (completionFraction * 0.25);

        AdaptationState state = stateFor(overall);
        List<AdaptationRecommendation> recommendations = buildRecommendations(context, state);

        return new AdaptationProfile(
                overall,
                accuracyValue,
                engagementValue,
                confidenceValue,
                completionFraction,
                state,
                context.feedbackStrengths(),
                context.feedbackImprovementAreas(),
                recommendations);
    }

    private AdaptationState stateFor(double overall) {
        if (overall < STRUGGLING_UPPER_BOUND) {
            return AdaptationState.STRUGGLING;
        }
        if (overall < DEVELOPING_UPPER_BOUND) {
            return AdaptationState.DEVELOPING;
        }
        if (overall < PROGRESSING_UPPER_BOUND) {
            return AdaptationState.PROGRESSING;
        }
        if (overall < PROFICIENT_UPPER_BOUND) {
            return AdaptationState.PROFICIENT;
        }
        return AdaptationState.EXCELLING;
    }

    private List<AdaptationRecommendation> buildRecommendations(AdaptationContext context, AdaptationState state) {
        List<AdaptationRecommendation> recommendations = new ArrayList<>();
        switch (state) {
            case STRUGGLING -> recommendations.add(AdaptationRecommendation.of(
                    "Slow the pacing and revisit prerequisite concepts next session.",
                    "Overall session performance was low across accuracy, engagement, and completion.",
                    AdaptationRecommendation.Priority.HIGH));
            case DEVELOPING -> recommendations.add(AdaptationRecommendation.of(
                    "Offer additional guided practice before increasing difficulty.",
                    "Signals improved during the session but did not settle into a steady state.",
                    AdaptationRecommendation.Priority.MEDIUM));
            case PROGRESSING -> recommendations.add(AdaptationRecommendation.of(
                    "Maintain current pacing and difficulty for the next session.",
                    "Session signals were solid without a standout strength or weakness.",
                    AdaptationRecommendation.Priority.LOW));
            case PROFICIENT -> recommendations.add(AdaptationRecommendation.of(
                    "Consider introducing slightly more challenging material next session.",
                    "Most reflected signals were strong this session.",
                    AdaptationRecommendation.Priority.LOW));
            case EXCELLING -> recommendations.add(AdaptationRecommendation.of(
                    "Advance to more challenging material or a new topic next session.",
                    "Every reflected signal was strong this session.",
                    AdaptationRecommendation.Priority.MEDIUM));
        }
        if (!context.feedbackImprovementAreas().isEmpty()) {
            recommendations.add(AdaptationRecommendation.of(
                    "Prioritize " + context.feedbackImprovementAreas().get(0) + " early in the next session.",
                    "Flagged as an improvement area in this session's feedback.",
                    AdaptationRecommendation.Priority.MEDIUM));
        }
        return recommendations;
    }
}
