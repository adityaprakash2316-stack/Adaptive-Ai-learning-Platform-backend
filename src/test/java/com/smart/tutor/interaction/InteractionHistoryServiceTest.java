package com.smart.tutor.interaction;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.lesson.LessonContent.LessonType;
import com.smart.tutor.model.InteractionHistory;
import com.smart.tutor.repository.InteractionHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link InteractionHistoryService} (Chapter 10D -- Student Interaction Engine,
 * "History Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies {@link InteractionHistoryService#record} maps every {@link InteractionContext} /
 * {@link InteractionEvaluation} / {@link InteractionState} / {@link InteractionResult} field onto
 * the durable {@link InteractionHistory} entity correctly, that the three read-only finders
 * delegate straight through to {@link InteractionHistoryRepository}, and that {@link
 * InteractionHistoryService#statistics()} returns {@link InteractionStatistics#empty()} when no
 * interaction has been evaluated yet and correctly aggregates an average score and a correctness
 * distribution over {@link InteractionHistoryRepository#findLatestInteractionPerSession()} --
 * mirroring {@code ConversationHistoryServiceTest}'s coverage style from Chapter 10B.
 */
@ExtendWith(MockitoExtension.class)
class InteractionHistoryServiceTest {

    @Mock
    private InteractionHistoryRepository repository;

    private InteractionHistoryService service;

    @BeforeEach
    void setUp() {
        service = new InteractionHistoryService(repository);
    }

    private InteractionContext context() {
        return InteractionContext.of("tutor-1", 10L, 20L, 1, LessonType.PRACTICE_INSTRUCTION,
                TutorStatus.RUNNING, "42", false, 5000L, 1, "42", null, InteractionState.initial());
    }

    private InteractionEvaluation evaluation() {
        return new InteractionEvaluation(
                InteractionEvaluation.CorrectnessLevel.CORRECT,
                InteractionScore.of(1.0),
                InteractionConfidence.inferred(0.8),
                InteractionScore.of(0.9),
                InteractionScore.of(1.0),
                InteractionScore.of(1.0),
                InteractionScore.of(0.95));
    }

    private InteractionState state() {
        return InteractionState.initial().withInteraction(InteractionEvaluation.CorrectnessLevel.CORRECT, 0.95);
    }

    private InteractionResult result() {
        return InteractionResult.of("interaction-tutor-1-1", evaluation(), 1, LessonType.PRACTICE_INSTRUCTION,
                InteractionSummary.of("Correct answer, high confidence."), 10L, 20L);
    }

    @Test
    void recordMapsContextEvaluationStateAndResultFieldsOntoHistoryEntity() {
        when(repository.save(any(InteractionHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        InteractionHistory history = service.record("tutor-1", context(), evaluation(), state(), result());

        assertThat(history.getInteractionId()).isEqualTo("interaction-tutor-1-1");
        assertThat(history.getTutorSessionId()).isEqualTo("tutor-1");
        assertThat(history.getStudentId()).isEqualTo(10L);
        assertThat(history.getSessionId()).isEqualTo(20L);
        assertThat(history.getInteractionNumber()).isEqualTo(state().interactionCount());
        assertThat(history.getCurrentExecutionStep()).isEqualTo(1);
        assertThat(history.getLessonType()).isEqualTo("PRACTICE_INSTRUCTION");
        assertThat(history.getCorrectness()).isEqualTo("CORRECT");
        assertThat(history.getInteractionScore()).isEqualTo(0.95);
        assertThat(history.getAccuracyScore()).isEqualTo(1.0);
        assertThat(history.getConfidenceScore()).isEqualTo(0.8);
        assertThat(history.getEngagementScore()).isEqualTo(0.9);
        assertThat(history.getParticipationScore()).isEqualTo(1.0);
        assertThat(history.getCompletionScore()).isEqualTo(1.0);
        assertThat(history.getAttemptNumber()).isEqualTo(1);
        assertThat(history.getResponseTimeMillis()).isEqualTo(5000L);
        assertThat(history.getSummaryHeadline()).isEqualTo("Correct answer, high confidence.");

        ArgumentCaptor<InteractionHistory> captor = ArgumentCaptor.forClass(InteractionHistory.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(history);
    }

    @Test
    void recordHandlesNullCurrentLessonGracefully() {
        when(repository.save(any(InteractionHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        InteractionResult resultWithNoLesson = InteractionResult.of("interaction-tutor-1-1", evaluation(), 1,
                null, InteractionSummary.of("Correct answer, high confidence."), 10L, 20L);

        InteractionHistory history = service.record("tutor-1", context(), evaluation(), state(),
                resultWithNoLesson);

        assertThat(history.getLessonType()).isNull();
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(new InteractionHistory()));

        assertThat(service.forStudent(10L)).hasSize(1);
    }

    @Test
    void forSessionDelegatesToRepository() {
        when(repository.findByTutorSessionIdOrderByInteractionNumberAsc("tutor-1"))
                .thenReturn(List.of(new InteractionHistory()));

        assertThat(service.forSession("tutor-1")).hasSize(1);
    }

    @Test
    void recentDelegatesToRepository() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new InteractionHistory()));

        assertThat(service.recent()).hasSize(1);
    }

    @Test
    void statisticsReturnsEmptyWhenNoInteractionsRecorded() {
        when(repository.findLatestInteractionPerSession()).thenReturn(List.of());

        assertThat(service.statistics()).isEqualTo(InteractionStatistics.empty());
    }

    @Test
    void statisticsAggregatesAverageScoreAndCorrectnessDistribution() {
        InteractionHistory correct = new InteractionHistory();
        correct.setCorrectness("CORRECT");
        correct.setInteractionScore(0.9);

        InteractionHistory incorrect = new InteractionHistory();
        incorrect.setCorrectness("INCORRECT");
        incorrect.setInteractionScore(0.1);

        when(repository.findLatestInteractionPerSession()).thenReturn(List.of(correct, incorrect));

        InteractionStatistics statistics = service.statistics();

        assertThat(statistics.totalInteractionTracks()).isEqualTo(2);
        assertThat(statistics.averageInteractionScore()).isEqualTo(0.5);
        assertThat(statistics.correctnessDistribution()).isEqualTo(Map.of("CORRECT", 1L, "INCORRECT", 1L));
    }
}
