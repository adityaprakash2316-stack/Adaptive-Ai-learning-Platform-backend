package com.smart.tutor.reflection;

import com.smart.tutor.difficulty.DifficultyScore;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class DifficultyEvaluator {

    private static final double TOO_HARD_ACCURACY_THRESHOLD = 0.4;
    private static final double TOO_EASY_ACCURACY_THRESHOLD = 0.9;

    public Result evaluate(ReflectionContext context) {
        Objects.requireNonNull(context, "context");

        double averageAccuracy = context.interactions().stream()
                .mapToDouble(ReflectionContext.InteractionSnapshot::accuracyScore)
                .average()
                .orElse(0.5);

        DifficultyScore challengeScore = context.difficultyProfile().challengeScore();

        boolean tooHard = challengeScore.band() == DifficultyScore.Band.HIGH
                && averageAccuracy < TOO_HARD_ACCURACY_THRESHOLD;
        boolean tooEasy = challengeScore.band() == DifficultyScore.Band.LOW
                && averageAccuracy > TOO_EASY_ACCURACY_THRESHOLD;

        double matchValue;
        String notes;
        if (tooHard) {
            matchValue = 0.25;
            notes = "Difficulty " + context.difficultyProfile().recommendedDifficulty()
                    + " appears too challenging given average accuracy of " + String.format("%.3f", averageAccuracy) + ".";
        } else if (tooEasy) {
            matchValue = 0.35;
            notes = "Difficulty " + context.difficultyProfile().recommendedDifficulty()
                    + " appears too easy given average accuracy of " + String.format("%.3f", averageAccuracy) + ".";
        } else {
            matchValue = 0.5 + (1.0 - Math.abs(averageAccuracy - 0.7)) * 0.5;
            notes = "Difficulty " + context.difficultyProfile().recommendedDifficulty()
                    + " appears reasonably matched to average accuracy of " + String.format("%.3f", averageAccuracy) + ".";
        }

        double combined = (matchValue + context.difficultyProfile().confidence().value()) / 2.0;

        return new Result(ReflectionScore.of(combined), !tooHard && !tooEasy, notes);
    }

    public record Result(ReflectionScore matchScore, boolean difficultyAppropriate, String notes) {
        public Result {
            Objects.requireNonNull(matchScore, "matchScore");
            Objects.requireNonNull(notes, "notes");
        }
    }
}
