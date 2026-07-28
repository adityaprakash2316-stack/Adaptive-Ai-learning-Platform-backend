package com.smart.tutor.strategy;
import java.time.LocalDateTime;
import java.util.List;
/**
 * Strategy Result (Chapter 9D -- Strategy Selection Engine).
 *
 * The one and only output of this chapter, per the brief's explicit
 * "The ONLY output of this chapter must be StrategyResult." Exactly the
 * fields the brief's OUTPUT section lists -- Strategy ID, Selected
 * Strategy, Strategy Confidence, Ranking Score, Selection Reason,
 * Alternative Strategies, Teacher Summary, Timestamp, Student ID,
 * Session ID -- plus the source {@code diagnosisId} this selection was
 * built from (so a caller can always trace a selection back to the
 * exact LearningDiagnosisResult it came from), the full {@link
 * StrategyExplanation} for any auditor that wants the itemized trail,
 * and the full {@link StrategyRanking} for any caller (Chapter 9E) that
 * needs every candidate's score, not just the winner's.
 *
 * Deliberately has no "executionPlan," "quiz," "hint," or "lesson"
 * field, and never will -- adding one would turn this chapter into
 * Chapter 9E's Execution Planning Engine. Chapter 9E consumes this
 * record as its own sole input, the same one-way relationship this
 * chapter has with LearningDiagnosisResult.
 */
public record StrategyResult(
        String strategyId,
        Long studentId,
        Long sessionId,
        String diagnosisId,
        StrategyConfidence confidence,
        StrategyType selectedStrategy,
        double rankingScore,
        String selectionReason,
        List<StrategyType> alternativeStrategies,
        StrategySummary teacherSummary,
        StrategyExplanation explanation,
        StrategyRanking ranking,
        LocalDateTime timestamp
) {
}
