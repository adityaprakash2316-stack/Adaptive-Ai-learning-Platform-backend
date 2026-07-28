package com.smart.tutor.feedback;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.interaction.InteractionSummary;
import com.smart.tutor.lesson.LessonContent.LessonType;
import com.smart.tutor.model.FeedbackHistory;
import com.smart.tutor.repository.FeedbackHistoryRepository;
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
 * Unit tests for {@link FeedbackHistoryService} (Chapter 10E -- Feedback &amp; Reflection Engine,
 * "History Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies {@link FeedbackHistoryService#record} maps every {@link ReflectionContext} /
 * {@link ReflectionProfile} / {@link FeedbackResult} field onto the durable {@link
 * FeedbackHistory} entity correctly, that the three read-only finders delegate straight through
 * to {@link FeedbackHistoryRepository}, and that {@link FeedbackHistoryService#statistics()}
 * returns {@link FeedbackStatistics#empty()} when no feedback has been generated yet and
 * correctly aggregates an average confidence, average session performance, and a feedback-type
 * distribution over {@link FeedbackHistoryRepository#findLatestFeedbackPerSession()} -- mirroring
 * {@code InteractionHistoryServiceTest}'s coverage style from Chapter 10D.
 */
@ExtendWith(MockitoExtension.class)
class FeedbackHistoryServiceTest {

    @Mock
    private FeedbackHistoryRepository repository;

    private FeedbackHistoryService service;

    @BeforeEach
    void setUp() {
        service = new FeedbackHistoryService(repository);
    }

    private ReflectionContext context() {
        InteractionScore mid = InteractionScore.of(0.6);
        return new ReflectionContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), mid, mid, mid, InteractionEvaluation.CorrectnessLevel.CORRECT,
                InteractionSummary.of("headline"), 3, 10, LessonType.PRACTICE_INSTRUCTION, "lesson-1", null,
                TutorStatus.RUNNING, false, false, 3);
    }

    private ReflectionProfile profile() {
        InteractionScore mid = InteractionScore.of(0.6);
        return new ReflectionProfile(mid, mid, InteractionConfidence.inferred(0.6), mid, mid, 3, 0.5, 0.6,
                ReflectionState.PROGRESSING, List.of("Good conceptual understanding"),
                List.of("Build confidence with additional low-stakes practice"));
    }

    private FeedbackResult result() {
        return FeedbackResult.of("feedback-tutor-1-interaction-1", "Correct! Well done.",
                FeedbackResult.FeedbackType.CORRECT_ANSWER_FEEDBACK, ReflectionSummary.of("headline", List.of()),
                "Keep it up.", List.of("Good conceptual understanding"),
                List.of("Build confidence with additional low-stakes practice"),
                FeedbackRecommendation.of("Continue", "rationale", FeedbackRecommendation.Priority.LOW),
                "Completed 3 of 10.", new FeedbackConfidence(0.8, 1.0, 1.0), 10L, 20L);
    }

    @Test
    void recordMapsContextProfileAndResultFieldsOntoHistoryEntity() {
        when(repository.save(any(FeedbackHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FeedbackHistory history = service.record(context(), profile(), result());

        assertThat(history.getFeedbackId()).isEqualTo("feedback-tutor-1-interaction-1");
        assertThat(history.getTutorSessionId()).isEqualTo("tutor-1");
        assertThat(history.getInteractionId()).isEqualTo("interaction-1");
        assertThat(history.getStudentId()).isEqualTo(10L);
        assertThat(history.getSessionId()).isEqualTo(20L);
        assertThat(history.getFeedbackType()).isEqualTo("CORRECT_ANSWER_FEEDBACK");
        assertThat(history.getReflectionState()).isEqualTo("PROGRESSING");
        assertThat(history.getFeedbackMessage()).isEqualTo("Correct! Well done.");
        assertThat(history.getMotivationMessage()).isEqualTo("Keep it up.");
        assertThat(history.getStrengths()).containsExactly("Good conceptual understanding");
        assertThat(history.getImprovementAreas())
                .containsExactly("Build confidence with additional low-stakes practice");
        assertThat(history.getNextRecommendation()).isEqualTo("Continue");
        assertThat(history.getSessionSummary()).isEqualTo("Completed 3 of 10.");
        assertThat(history.getFeedbackConfidenceOverall()).isEqualTo(0.8);
        assertThat(history.getCurrentSessionPerformance()).isEqualTo(0.6);

        ArgumentCaptor<FeedbackHistory> captor = ArgumentCaptor.forClass(FeedbackHistory.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(history);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(new FeedbackHistory()));

        assertThat(service.forStudent(10L)).hasSize(1);
    }

    @Test
    void forSessionDelegatesToRepository() {
        when(repository.findByTutorSessionIdOrderByCreatedAtAsc("tutor-1"))
                .thenReturn(List.of(new FeedbackHistory()));

        assertThat(service.forSession("tutor-1")).hasSize(1);
    }

    @Test
    void recentDelegatesToRepository() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new FeedbackHistory()));

        assertThat(service.recent()).hasSize(1);
    }

    @Test
    void statisticsReturnsEmptyWhenNoFeedbackRecorded() {
        when(repository.findLatestFeedbackPerSession()).thenReturn(List.of());

        assertThat(service.statistics()).isEqualTo(FeedbackStatistics.empty());
    }

    @Test
    void statisticsAggregatesAverageConfidenceAndTypeDistribution() {
        FeedbackHistory correct = new FeedbackHistory();
        correct.setFeedbackType("CORRECT_ANSWER_FEEDBACK");
        correct.setFeedbackConfidenceOverall(0.9);
        correct.setCurrentSessionPerformance(0.8);

        FeedbackHistory incorrect = new FeedbackHistory();
        incorrect.setFeedbackType("INCORRECT_ANSWER_FEEDBACK");
        incorrect.setFeedbackConfidenceOverall(0.5);
        incorrect.setCurrentSessionPerformance(0.3);

        when(repository.findLatestFeedbackPerSession()).thenReturn(List.of(correct, incorrect));

        FeedbackStatistics statistics = service.statistics();

        assertThat(statistics.totalFeedbackGenerated()).isEqualTo(2);
        assertThat(statistics.averageFeedbackConfidence()).isEqualTo(0.7);
        assertThat(statistics.averageSessionPerformance()).isEqualTo(0.55);
        assertThat(statistics.feedbackTypeDistribution())
                .isEqualTo(Map.of("CORRECT_ANSWER_FEEDBACK", 1L, "INCORRECT_ANSWER_FEEDBACK", 1L));
    }
}
