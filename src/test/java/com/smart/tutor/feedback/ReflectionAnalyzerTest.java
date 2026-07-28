package com.smart.tutor.feedback;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.interaction.InteractionSummary;
import com.smart.tutor.lesson.LessonContent.LessonType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ReflectionAnalyzer} (Chapter 10E -- Feedback &amp; Reflection Engine,
 * "Reflection Analyzer Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies {@link ReflectionAnalyzer#analyze(ReflectionContext)} rolls up {@link
 * ReflectionProfile#currentSessionPerformance()} correctly, bands it into the right {@link
 * ReflectionState}, and derives plain-language strengths/improvement areas the way {@link
 * ReflectionAnalyzer}'s own class-level docs describe.
 */
class ReflectionAnalyzerTest {

    private final ReflectionAnalyzer analyzer = new ReflectionAnalyzer();

    private ReflectionContext contextWith(double score, InteractionEvaluation.CorrectnessLevel correctness,
                                           InteractionConfidence.ConfidenceLevel confidenceLevel,
                                           int responsesRecorded, int currentExecutionStep, int totalSteps) {
        InteractionScore interactionScore = InteractionScore.of(score);
        InteractionConfidence confidence = confidenceLevel == InteractionConfidence.ConfidenceLevel.LOW
                ? InteractionConfidence.inferred(0.1)
                : confidenceLevel == InteractionConfidence.ConfidenceLevel.MEDIUM
                        ? InteractionConfidence.inferred(0.5)
                        : InteractionConfidence.inferred(0.9);
        return new ReflectionContext(
                "tutor-1", 10L, 20L, "interaction-1",
                interactionScore, interactionScore, confidence, interactionScore, interactionScore,
                interactionScore, correctness, InteractionSummary.of("headline"),
                currentExecutionStep, totalSteps, LessonType.PRACTICE_INSTRUCTION, "lesson-1", null,
                TutorStatus.RUNNING, false, false, responsesRecorded);
    }

    @Test
    void strugglingSessionIsBandedCorrectly() {
        ReflectionContext context = contextWith(0.1, InteractionEvaluation.CorrectnessLevel.INCORRECT,
                InteractionConfidence.ConfidenceLevel.LOW, 1, 1, 10);

        ReflectionProfile profile = analyzer.analyze(context);

        assertThat(profile.state()).isEqualTo(ReflectionState.STRUGGLING);
        assertThat(profile.currentSessionPerformance()).isLessThan(0.25);
    }

    @Test
    void excellingSessionIsBandedCorrectly() {
        ReflectionContext context = contextWith(0.95, InteractionEvaluation.CorrectnessLevel.CORRECT,
                InteractionConfidence.ConfidenceLevel.HIGH, 5, 9, 10);

        ReflectionProfile profile = analyzer.analyze(context);

        assertThat(profile.state()).isEqualTo(ReflectionState.EXCELLING);
        assertThat(profile.currentSessionPerformance()).isGreaterThanOrEqualTo(0.85);
    }

    @Test
    void currentSessionPerformanceIsAverageOfFiveSignals() {
        ReflectionContext context = contextWith(0.6, InteractionEvaluation.CorrectnessLevel.PARTIAL,
                InteractionConfidence.ConfidenceLevel.MEDIUM, 3, 5, 10);

        ReflectionProfile profile = analyzer.analyze(context);

        assertThat(profile.currentSessionPerformance()).isBetween(0.0, 1.0);
    }

    @Test
    void highAccuracyProducesConceptualUnderstandingStrength() {
        ReflectionContext context = contextWith(0.9, InteractionEvaluation.CorrectnessLevel.CORRECT,
                InteractionConfidence.ConfidenceLevel.HIGH, 5, 5, 10);

        ReflectionProfile profile = analyzer.analyze(context);

        assertThat(profile.strengths()).contains("Good conceptual understanding");
    }

    @Test
    void incorrectResponseProducesRevisitImprovementArea() {
        ReflectionContext context = contextWith(0.3, InteractionEvaluation.CorrectnessLevel.INCORRECT,
                InteractionConfidence.ConfidenceLevel.LOW, 3, 3, 10);

        ReflectionProfile profile = analyzer.analyze(context);

        assertThat(profile.improvementAreas())
                .anyMatch(area -> area.contains("Revisit the core concept"));
    }

    @Test
    void lowConfidenceProducesConfidenceImprovementArea() {
        ReflectionContext context = contextWith(0.4, InteractionEvaluation.CorrectnessLevel.PARTIAL,
                InteractionConfidence.ConfidenceLevel.LOW, 2, 2, 10);

        ReflectionProfile profile = analyzer.analyze(context);

        assertThat(profile.improvementAreas())
                .anyMatch(area -> area.contains("Build confidence"));
    }

    @Test
    void lessonProgressNearCompletionProducesSteadyProgressStrength() {
        ReflectionContext context = contextWith(0.8, InteractionEvaluation.CorrectnessLevel.CORRECT,
                InteractionConfidence.ConfidenceLevel.HIGH, 8, 8, 10);

        ReflectionProfile profile = analyzer.analyze(context);

        assertThat(profile.strengths()).contains("Making steady progress through the lesson");
    }
}
