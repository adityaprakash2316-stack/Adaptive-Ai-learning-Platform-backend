package com.smart.tutor.feedback;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.interaction.InteractionSummary;
import com.smart.tutor.lesson.LessonContent.LessonType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link FeedbackManager} (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Verifies {@link FeedbackManager#process(ReflectionContext)} calls {@link ReflectionAnalyzer}
 * then {@link FeedbackGenerator} in that order, and builds a {@link ReflectionSummary} headline
 * that matches each {@link ReflectionState} band -- mirroring {@code
 * InteractionManagerTest}'s coverage style from Chapter 10D.
 */
@ExtendWith(MockitoExtension.class)
class FeedbackManagerTest {

    @Mock
    private ReflectionAnalyzer analyzer;

    @Mock
    private FeedbackGenerator generator;

    private FeedbackManager manager;

    @BeforeEach
    void setUp() {
        manager = new FeedbackManager(analyzer, generator);
    }

    private ReflectionContext context() {
        InteractionScore mid = InteractionScore.of(0.6);
        return new ReflectionContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), mid, mid, mid, InteractionEvaluation.CorrectnessLevel.CORRECT,
                InteractionSummary.of("headline"), 3, 10, LessonType.PRACTICE_INSTRUCTION, "lesson-1", null,
                TutorStatus.RUNNING, false, false, 3);
    }

    private ReflectionProfile profileWith(ReflectionState state) {
        InteractionScore mid = InteractionScore.of(0.6);
        return new ReflectionProfile(mid, mid, InteractionConfidence.inferred(0.6), mid, mid, 3, 0.5, 0.6, state,
                List.of(), List.of());
    }

    private FeedbackGenerator.GeneratedFeedback generated() {
        return new FeedbackGenerator.GeneratedFeedback(FeedbackResult.FeedbackType.CORRECT_ANSWER_FEEDBACK,
                "message", "motivation", FeedbackRecommendation.of("recommendation", "rationale",
                FeedbackRecommendation.Priority.LOW), "session summary");
    }

    @Test
    void processCallsAnalyzerThenGeneratorAndBuildsSummary() {
        ReflectionProfile profile = profileWith(ReflectionState.PROGRESSING);
        when(analyzer.analyze(context())).thenReturn(profile);
        when(generator.generate(context(), profile)).thenReturn(generated());

        FeedbackManager.FeedbackDecision decision = manager.process(context());

        assertThat(decision.profile()).isEqualTo(profile);
        assertThat(decision.generated()).isEqualTo(generated());
        assertThat(decision.summary().headline()).isEqualTo("This session is going steadily.");
    }

    @Test
    void summaryHighlightsIncludeCheckpointNoteWhenAtCheckpoint() {
        InteractionScore mid = InteractionScore.of(0.6);
        ReflectionContext checkpointContext = new ReflectionContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), mid, mid, mid, InteractionEvaluation.CorrectnessLevel.CORRECT,
                InteractionSummary.of("headline"), 3, 10, LessonType.PRACTICE_INSTRUCTION, "lesson-1", null,
                TutorStatus.RUNNING, true, true, 3);
        ReflectionProfile profile = profileWith(ReflectionState.PROGRESSING);
        when(analyzer.analyze(checkpointContext)).thenReturn(profile);
        when(generator.generate(checkpointContext, profile)).thenReturn(generated());

        FeedbackManager.FeedbackDecision decision = manager.process(checkpointContext);

        assertThat(decision.summary().highlights()).anyMatch(h -> h.contains("blocking checkpoint"));
    }

    @Test
    void excellingStateProducesExcellentHeadline() {
        ReflectionProfile profile = profileWith(ReflectionState.EXCELLING);
        when(analyzer.analyze(context())).thenReturn(profile);
        when(generator.generate(context(), profile)).thenReturn(generated());

        FeedbackManager.FeedbackDecision decision = manager.process(context());

        assertThat(decision.summary().headline()).isEqualTo("This session is going excellently.");
    }

    @Test
    void strugglingStateProducesChallengingHeadline() {
        ReflectionProfile profile = profileWith(ReflectionState.STRUGGLING);
        when(analyzer.analyze(context())).thenReturn(profile);
        when(generator.generate(context(), profile)).thenReturn(generated());

        FeedbackManager.FeedbackDecision decision = manager.process(context());

        assertThat(decision.summary().headline()).contains("challenging");
    }
}
