package com.smart.tutor.reflection;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class ReflectionFactory {

    public ReflectionReport build(Long studentId, ReflectionContext context, SelfReflectionEngine.Outcome outcome) {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(outcome, "outcome");

        ReflectionResult result = outcome.result();
        String reflectionId = "reflection-" + studentId + "-" + System.currentTimeMillis();

        double overallConfidenceValue = List.of(
                        context.recommendationResult().confidence().value(),
                        context.difficultyProfile().confidence().value(),
                        context.knowledgeGapReport().confidence().value(),
                        context.personalizationProfile().confidenceScore().value())
                .stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        ReflectionConfidence reflectionConfidence = ReflectionConfidence.of(overallConfidenceValue);

        List<ReflectionObservation> strengths = new ArrayList<>();
        List<ReflectionObservation> weaknesses = new ArrayList<>();
        List<ReflectionObservation> improvementOpportunities = new ArrayList<>();

        classify(strengths, weaknesses, improvementOpportunities, result.recommendationEvaluation().effectiveness(),
                "recommendation", "Recommendation effectiveness");
        classify(strengths, weaknesses, improvementOpportunities, result.difficultyEvaluation().matchScore(),
                "difficulty", "Difficulty match");
        classify(strengths, weaknesses, improvementOpportunities, result.learningPathEvaluation().pathEffectiveness(),
                "learningPath", "Learning path effectiveness");
        classify(strengths, weaknesses, improvementOpportunities,
                result.goalAchievementEvaluation().achievementScore(), "goals", "Goal achievement");
        classify(strengths, weaknesses, improvementOpportunities, result.studentProgressEvaluation().progressScore(),
                "studentProgress", "Student progress");
        classify(strengths, weaknesses, improvementOpportunities,
                result.learningEffectivenessEvaluation().effectivenessScore(), "learningEffectiveness",
                "Learning effectiveness");

        ReflectionSummary summary = buildSummary(context, result, reflectionConfidence);

        return ReflectionReport.of(
                reflectionId,
                studentId,
                result.decisionQuality(),
                result.decisionQuality(),
                result.recommendationEvaluation().effectiveness(),
                result.difficultyEvaluation().matchScore(),
                result.learningPathEvaluation().pathEffectiveness(),
                result.goalAchievementEvaluation().achievementScore(),
                result.learningEffectivenessEvaluation().effectivenessScore(),
                strengths,
                weaknesses,
                improvementOpportunities,
                reflectionConfidence,
                result.insights(),
                summary);
    }

    private void classify(List<ReflectionObservation> strengths, List<ReflectionObservation> weaknesses,
                           List<ReflectionObservation> improvementOpportunities, ReflectionScore score,
                           String dimension, String label) {
        if (score.band() == ReflectionScore.Band.HIGH) {
            strengths.add(ReflectionObservation.of(ReflectionObservation.Type.STRENGTH,
                    label + " is strong at " + String.format("%.3f", score.value()) + ".", dimension));
        } else if (score.band() == ReflectionScore.Band.LOW) {
            weaknesses.add(ReflectionObservation.of(ReflectionObservation.Type.WEAKNESS,
                    label + " is weak at " + String.format("%.3f", score.value()) + ".", dimension));
        } else {
            improvementOpportunities.add(ReflectionObservation.of(ReflectionObservation.Type.IMPROVEMENT_OPPORTUNITY,
                    label + " has room to improve, currently at " + String.format("%.3f", score.value()) + ".",
                    dimension));
        }
    }

    private ReflectionSummary buildSummary(ReflectionContext context, ReflectionResult result,
                                            ReflectionConfidence reflectionConfidence) {
        String headline = "Self reflection for student " + context.studentId() + " shows decision quality of "
                + String.format("%.3f", result.decisionQuality().value()) + " (" + result.decisionQuality().band()
                + ").";

        List<String> highlights = new ArrayList<>();
        highlights.add("Decision quality: " + result.decisionQuality().band());
        highlights.add("Recommendation effectiveness: " + result.recommendationEvaluation().effectiveness().band());
        highlights.add("Difficulty match: " + result.difficultyEvaluation().matchScore().band());
        highlights.add("Learning path effectiveness: " + result.learningPathEvaluation().pathEffectiveness().band());
        highlights.add("Goal achievement: " + result.goalAchievementEvaluation().achievementScore().band());
        highlights.add("Learning effectiveness: "
                + result.learningEffectivenessEvaluation().effectivenessScore().band());
        highlights.add("Reflection confidence: " + reflectionConfidence.band());

        return ReflectionSummary.of(headline, highlights);
    }
}
