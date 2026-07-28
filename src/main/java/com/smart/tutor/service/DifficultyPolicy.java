package com.smart.tutor.service;

/**
 * The mastery -> difficulty decision, abstracted behind an interface.
 * DifficultyEngine (rule-based, today's HARD/EASY threshold logic) is the
 * default implementation. This is the seam the Behavior Prediction Engine's
 * "recommended difficulty" output plugs into later, without
 * PromptBuilderService or QuizPromptBuilderService ever needing to change.
 */
public interface DifficultyPolicy {

    DifficultyLevel resolve(Double masteryScore);

    String instructionFor(Double masteryScore);
}
