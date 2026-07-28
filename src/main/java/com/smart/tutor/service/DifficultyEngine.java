package com.smart.tutor.service;

import org.springframework.stereotype.Service;

/**
 * Centralizes the mastery -> difficulty decision so PromptBuilderService,
 * QuizPromptBuilderService, and anything else don't each hardcode their own
 * thresholds. Backend decides difficulty; the LLM just writes to it.
 */
@Service
public class DifficultyEngine implements DifficultyPolicy {

    private static final double HARD_THRESHOLD = 0.7;
    private static final double EASY_THRESHOLD = 0.3;

    @Override
    public DifficultyLevel resolve(Double masteryScore) {
        double mastery = masteryScore != null ? masteryScore : 0.0;
        if (mastery >= HARD_THRESHOLD) return DifficultyLevel.HARD;
        if (mastery < EASY_THRESHOLD) return DifficultyLevel.EASY;
        return DifficultyLevel.MEDIUM;
    }

    @Override
    public String instructionFor(Double masteryScore) {
        return switch (resolve(masteryScore)) {
            case HARD -> "Difficulty note: this student has high mastery signals -- push complexity, "
                    + "skip basic scaffolding, use less hand-holding.";
            case EASY -> "Difficulty note: this student has low mastery signals -- use simpler language, "
                    + "concrete examples, and more scaffolding before abstracting.";
            case MEDIUM -> "Difficulty note: this student has moderate mastery -- balance guidance with challenge.";
        };
    }
}
