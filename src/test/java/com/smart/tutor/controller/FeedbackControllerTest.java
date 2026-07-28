package com.smart.tutor.controller;

import com.smart.tutor.feedback.FeedbackConfidence;
import com.smart.tutor.feedback.FeedbackMapper;
import com.smart.tutor.feedback.FeedbackMetrics;
import com.smart.tutor.feedback.FeedbackRecommendation;
import com.smart.tutor.feedback.FeedbackResult;
import com.smart.tutor.feedback.FeedbackService;
import com.smart.tutor.feedback.FeedbackStatistics;
import com.smart.tutor.feedback.ReflectionContext;
import com.smart.tutor.feedback.ReflectionSummary;
import com.smart.tutor.feedback.dto.FeedbackDTO;
import com.smart.tutor.feedback.dto.FeedbackGenerateRequest;
import com.smart.tutor.model.FeedbackHistory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link FeedbackController} (Chapter 10E -- Feedback &amp; Reflection Engine,
 * "Controller Tests" category from the chapter brief's TESTING section).
 *
 * <p>Every collaborator is mocked -- this test verifies request/response wiring and delegation
 * only, mirroring the unit-test half of {@code InteractionControllerTest} from Chapter 10D (the
 * {@code FeedbackControllerIT} counterpart in this batch exercises the same endpoints through a
 * real {@code MockMvc} request/JSON round trip instead). Unlike {@code InteractionControllerTest},
 * this controller has no {@code TutorSessionService} collaborator to mock -- {@link
 * FeedbackController#generate} builds its {@link ReflectionContext} directly from the request
 * body, per {@link FeedbackGenerateRequest}'s own documented INPUT boundary.
 */
@ExtendWith(MockitoExtension.class)
class FeedbackControllerTest {

    @Mock
    private FeedbackService feedbackService;

    @Mock
    private FeedbackMapper mapper;

    private FeedbackController controller;

    @BeforeEach
    void setUp() {
        controller = new FeedbackController(feedbackService, mapper);
    }

    private FeedbackGenerateRequest generateRequest() {
        return new FeedbackGenerateRequest("tutor-1", 10L, 20L, "interaction-1", 0.6, 0.6, 0.6,
                "INFERRED", 0.6, 0.6, 0.6, "CORRECT", "headline", null, 3, 10,
                "PRACTICE_INSTRUCTION", "lesson-1", "RUNNING", false, false, 3);
    }

    private FeedbackResult result() {
        FeedbackConfidence confidence = new FeedbackConfidence(0.8, 1.0, 1.0);
        FeedbackRecommendation recommendation = FeedbackRecommendation.of(
                "recommendation", "rationale", FeedbackRecommendation.Priority.LOW);
        return FeedbackResult.of("feedback-tutor-1-interaction-1", "message",
                FeedbackResult.FeedbackType.CORRECT_ANSWER_FEEDBACK,
                ReflectionSummary.of("headline", List.of()), "motivation",
                List.of("Strong participation"), List.of("Explain base cases"), recommendation,
                "session summary", confidence, 10L, 20L);
    }

    private FeedbackDTO dto() {
        return new FeedbackDTO("feedback-tutor-1-interaction-1", 10L, 20L, "message",
                "CORRECT_ANSWER_FEEDBACK", "headline", List.of(), "motivation",
                List.of("Strong participation"), List.of("Explain base cases"), "recommendation",
                "LOW", "session summary", 0.8, true, LocalDateTime.now());
    }

    @Test
    void generateBuildsReflectionContextAndDelegatesToFeedbackService() {
        FeedbackDTO expectedDto = dto();
        when(feedbackService.generate(any(ReflectionContext.class))).thenReturn(result());
        when(mapper.toDto(result())).thenReturn(expectedDto);

        var response = controller.generate(generateRequest());

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(expectedDto);

        ArgumentCaptor<ReflectionContext> captor = ArgumentCaptor.forClass(ReflectionContext.class);
        verify(feedbackService).generate(captor.capture());
        assertThat(captor.getValue().tutorSessionId()).isEqualTo("tutor-1");
        assertThat(captor.getValue().studentId()).isEqualTo(10L);
        assertThat(captor.getValue().interactionId()).isEqualTo("interaction-1");
        assertThat(captor.getValue().responsesRecorded()).isEqualTo(3);
    }

    @Test
    void generateBuildsSelfReportedConfidenceWhenSourceIsSelfReported() {
        FeedbackGenerateRequest selfReported = new FeedbackGenerateRequest("tutor-1", 10L, 20L, "interaction-1",
                0.6, 0.6, 0.6, "SELF_REPORTED", 0.6, 0.6, 0.6, "CORRECT", "headline", null, 3, 10,
                "PRACTICE_INSTRUCTION", "lesson-1", "RUNNING", false, false, 3);
        when(feedbackService.generate(any(ReflectionContext.class))).thenReturn(result());
        when(mapper.toDto(result())).thenReturn(dto());

        controller.generate(selfReported);

        ArgumentCaptor<ReflectionContext> captor = ArgumentCaptor.forClass(ReflectionContext.class);
        verify(feedbackService).generate(captor.capture());
        assertThat(captor.getValue().confidence().source())
                .isEqualTo(com.smart.tutor.interaction.InteractionConfidence.Source.SELF_REPORTED);
    }

    @Test
    void generateBuildsInteractionSummaryWithKeyObservationWhenPresent() {
        FeedbackGenerateRequest withObservation = new FeedbackGenerateRequest("tutor-1", 10L, 20L, "interaction-1",
                0.6, 0.6, 0.6, "INFERRED", 0.6, 0.6, 0.6, "CORRECT", "headline", "observed detail", 3, 10,
                "PRACTICE_INSTRUCTION", "lesson-1", "RUNNING", false, false, 3);
        when(feedbackService.generate(any(ReflectionContext.class))).thenReturn(result());
        when(mapper.toDto(result())).thenReturn(dto());

        controller.generate(withObservation);

        ArgumentCaptor<ReflectionContext> captor = ArgumentCaptor.forClass(ReflectionContext.class);
        verify(feedbackService).generate(captor.capture());
        assertThat(captor.getValue().interactionSummary().keyObservation()).isEqualTo("observed detail");
    }

    @Test
    void generateBuildsNullCurrentLessonTypeWhenAbsent() {
        FeedbackGenerateRequest noLesson = new FeedbackGenerateRequest("tutor-1", 10L, 20L, "interaction-1",
                0.6, 0.6, 0.6, "INFERRED", 0.6, 0.6, 0.6, "CORRECT", "headline", null, 3, 10,
                null, "lesson-1", "RUNNING", false, false, 3);
        when(feedbackService.generate(any(ReflectionContext.class))).thenReturn(result());
        when(mapper.toDto(result())).thenReturn(dto());

        controller.generate(noLesson);

        ArgumentCaptor<ReflectionContext> captor = ArgumentCaptor.forClass(ReflectionContext.class);
        verify(feedbackService).generate(captor.capture());
        assertThat(captor.getValue().currentLesson()).isNull();
    }

    @Test
    void historyDelegatesToFeedbackServiceHistoryForStudent() {
        when(feedbackService.historyForStudent(10L)).thenReturn(List.of(new FeedbackHistory()));

        var response = controller.history(10L);

        assertThat(response.getBody()).hasSize(1);
        verify(feedbackService).historyForStudent(10L);
    }

    @Test
    void metricsDelegatesToFeedbackServiceMetricsSnapshot() {
        FeedbackMetrics.FeedbackMetricsSnapshot snapshot = new FeedbackMetrics.FeedbackMetricsSnapshot(
                10, 4, 2, 1, 1, 1, 1, 1, 0.75, 0.6, 0.8);
        when(feedbackService.metricsSnapshot()).thenReturn(snapshot);

        var response = controller.metrics();

        assertThat(response.getBody()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToFeedbackServiceStatistics() {
        FeedbackStatistics statistics = new FeedbackStatistics(0, 0.0, 0.0, Map.of());
        when(feedbackService.statistics()).thenReturn(statistics);

        var response = controller.statistics();

        assertThat(response.getBody()).isSameAs(statistics);
    }
}
