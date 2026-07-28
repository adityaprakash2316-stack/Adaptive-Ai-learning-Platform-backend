package com.smart.tutor.difficulty;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class DifficultyAdaptationAnalyzer {

    private static final double PACE_WEIGHT = 0.3;
    private static final double CHALLENGE_WEIGHT = 0.35;
    private static final double MASTERY_WEIGHT = 0.35;
    private static final double DECREASE_READINESS_UPPER_BOUND = 0.35;

    private final LearningPaceEvaluator learningPaceEvaluator;
    private final ChallengeLevelEvaluator challengeLevelEvaluator;
    private final MasteryThresholdEvaluator masteryThresholdEvaluator;
    private final DifficultyPolicy policy;

    public DifficultyAdaptationAnalyzer(LearningPaceEvaluator learningPaceEvaluator,
                                         ChallengeLevelEvaluator challengeLevelEvaluator,
                                         MasteryThresholdEvaluator masteryThresholdEvaluator,
                                         DifficultyPolicy policy) {
        this.learningPaceEvaluator = learningPaceEvaluator;
        this.challengeLevelEvaluator = challengeLevelEvaluator;
        this.masteryThresholdEvaluator = masteryThresholdEvaluator;
        this.policy = policy;
    }

    public DifficultyRecommendation analyze(DifficultyContext context) {
        Objects.requireNonNull(context, "context");

        LearningPaceEvaluator.Result paceResult = learningPaceEvaluator.evaluate(context);
        ChallengeLevelEvaluator.Result challengeResult = challengeLevelEvaluator.evaluate(context);
        MasteryThresholdEvaluator.Result masteryResult = masteryThresholdEvaluator.evaluate(context);

        double combinedScore = paceResult.paceScore().value() * PACE_WEIGHT
                + challengeResult.challengeBalanceScore().value() * CHALLENGE_WEIGHT
                + masteryResult.readinessScore().value() * MASTERY_WEIGHT;
        DifficultyScore challengeScore = DifficultyScore.of(combinedScore);
        DifficultyLevel level = policy.levelFor(challengeScore.value());

        double combinedConfidence = (paceResult.confidence().value() + challengeResult.confidence().value()
                + masteryResult.confidence().value()) / 3.0;
        DifficultyConfidence confidence = DifficultyConfidence.of(combinedConfidence);

        List<DifficultyAdjustment> adjustments = buildAdjustments(paceResult, challengeResult, masteryResult);
        String explanation = buildExplanation(context, level, challengeScore, paceResult, challengeResult,
                masteryResult);

        return DifficultyRecommendation.of(level, challengeScore, confidence, adjustments, explanation);
    }

    private List<DifficultyAdjustment> buildAdjustments(LearningPaceEvaluator.Result paceResult,
                                                          ChallengeLevelEvaluator.Result challengeResult,
                                                          MasteryThresholdEvaluator.Result masteryResult) {
        List<DifficultyAdjustment> adjustments = new ArrayList<>();

        DifficultyAdjustment.Direction paceDirection = switch (paceResult.pace()) {
            case TOO_FAST -> DifficultyAdjustment.Direction.INCREASE;
            case TOO_SLOW -> DifficultyAdjustment.Direction.DECREASE;
            case ON_PACE -> DifficultyAdjustment.Direction.MAINTAIN;
        };
        adjustments.add(DifficultyAdjustment.of(DifficultyAdjustment.Source.LEARNING_PACE, paceDirection,
                paceResult.paceScore().value(), paceResult.reason()));

        DifficultyAdjustment.Direction challengeDirection = switch (challengeResult.balance()) {
            case CAN_INCREASE -> DifficultyAdjustment.Direction.INCREASE;
            case SHOULD_DECREASE -> DifficultyAdjustment.Direction.DECREASE;
            case BALANCED -> DifficultyAdjustment.Direction.MAINTAIN;
        };
        adjustments.add(DifficultyAdjustment.of(DifficultyAdjustment.Source.CHALLENGE_LEVEL, challengeDirection,
                challengeResult.challengeBalanceScore().value(), challengeResult.reason()));

        DifficultyAdjustment.Direction masteryDirection;
        if (masteryResult.readyForAdvancement()) {
            masteryDirection = DifficultyAdjustment.Direction.INCREASE;
        } else if (masteryResult.readinessScore().value() <= DECREASE_READINESS_UPPER_BOUND) {
            masteryDirection = DifficultyAdjustment.Direction.DECREASE;
        } else {
            masteryDirection = DifficultyAdjustment.Direction.MAINTAIN;
        }
        adjustments.add(DifficultyAdjustment.of(DifficultyAdjustment.Source.MASTERY_THRESHOLD, masteryDirection,
                masteryResult.readinessScore().value(), masteryResult.reason()));

        return adjustments;
    }

    private String buildExplanation(DifficultyContext context, DifficultyLevel level, DifficultyScore challengeScore,
                                     LearningPaceEvaluator.Result paceResult,
                                     ChallengeLevelEvaluator.Result challengeResult,
                                     MasteryThresholdEvaluator.Result masteryResult) {
        return "Student " + context.studentId() + " is recommended difficulty " + level
                + " with challenge score " + String.format("%.2f", challengeScore.value())
                + " (band " + challengeScore.band() + "). Pace: " + paceResult.pace()
                + ". Challenge balance: " + challengeResult.balance()
                + ". Mastery readiness: " + (masteryResult.readyForAdvancement() ? "ready" : "not ready") + ".";
    }
}
