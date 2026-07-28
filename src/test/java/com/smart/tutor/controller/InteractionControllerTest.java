package com.smart.tutor.controller;

import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorSessionService;
import com.smart.tutor.adaptive.TutorState;
import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionContext;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionMapper;
import com.smart.tutor.interaction.InteractionMetrics;
import com.smart.tutor.interaction.InteractionResult;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.interaction.InteractionService;
import com.smart.tutor.interaction.InteractionStatistics;
import com.smart.tutor.interaction.InteractionSummary;
import com.smart.tutor.interaction.dto.InteractionDTO;
import com.smart.tutor.interaction.dto.InteractionEvaluateRequest;
import com.smart.tutor.interaction.dto.InteractionRespondRequest;
import com.smart.tutor.lesson.LessonContent.LessonType;
import com.smart.tutor.model.InteractionHistory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link InteractionController} (Chapter 10D -- Student Interaction Engine,
 * "Controller Tests" category from the chapter brief's TESTING section).
 *
 * <p>Every collaborator is mocked -- this test verifies request/response wiring and delegation
 * only, mirroring the unit-test half of {@code LessonControllerTest} from Chapter 10C (the {@code
 * InteractionControllerIT} counterpart in this batch exercises the same endpoints through a real
 * {@code MockMvc} request/JSON round trip instead).
 */
@ExtendWith(MockitoExtension.class)
class InteractionControllerTest {

    @Mock
    private InteractionService interactionService;

    @Mock
    private InteractionMapper mapper;

    @Mock
    private TutorSessionService tutorSessionService;

    private InteractionController controller;

    @BeforeEach
    void setUp() {
        controller = new InteractionController(interactionService, mapper, tutorSessionService);
    }

    private TutorSession session() {
        TutorContext.StepSnapshot step = new TutorContext.StepSnapshot(
                1, "PRACTICE", "PRACTICE", "description", "objective", "outcome", 5);
        TutorContext context = new TutorContext(
                "exec-1", "plan-1", 10L, 20L, List.of(step), Set.of(), Set.of(), 10, LocalDateTime.now());
        TutorState state = TutorState.initial(1);
        return new TutorSession("tutor-1", 10L, 20L, context, state, List.of(),
                LocalDateTime.now(), LocalDateTime.now());
    }

    private InteractionResult result() {
        InteractionEvaluation evaluation = new InteractionEvaluation(
                InteractionEvaluation.CorrectnessLevel.CORRECT,
                InteractionScore.of(1.0),
                InteractionConfidence.inferred(0.8),
                InteractionScore.of(0.9),
                InteractionScore.of(1.0),
                InteractionScore.of(1.0),
                InteractionScore.of(0.95));
        return InteractionResult.of("interaction-tutor-1-1", evaluation, 1, LessonType.PRACTICE_INSTRUCTION,
                InteractionSummary.of("Correct answer, high confidence."), 10L, 20L);
    }

    private InteractionDTO dto() {
        return new InteractionDTO("interaction-tutor-1-1", 10L, 20L, 0.95, "HIGH", 1.0, 0.8, "HIGH",
                0.9, 1.0, 1.0, "CORRECT", 1, "PRACTICE_INSTRUCTION", "Correct answer, high confidence.",
                null, LocalDateTime.now());
    }

    private InteractionRespondRequest respondRequest() {
        return new InteractionRespondRequest("tutor-1", 1, "PRACTICE_INSTRUCTION", "42", false, 5000L, 1,
                "42", null);
    }

    private InteractionEvaluateRequest evaluateRequest() {
        return new InteractionEvaluateRequest("tutor-1", 1, "PRACTICE_INSTRUCTION", "42", false, 5000L, 1,
                "42", null);
    }

    @Test
    void respondResolvesSessionAndDelegatesToInteractionService() {
        InteractionDTO expectedDto = dto();
        when(tutorSessionService.current("tutor-1")).thenReturn(session());
        when(interactionService.respond(any(InteractionContext.class))).thenReturn(result());
        when(mapper.toDto(result())).thenReturn(expectedDto);

        var response = controller.respond(respondRequest());

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(expectedDto);

        ArgumentCaptor<InteractionContext> captor = ArgumentCaptor.forClass(InteractionContext.class);
        verify(interactionService).respond(captor.capture());
        assertThat(captor.getValue().tutorSessionId()).isEqualTo("tutor-1");
        assertThat(captor.getValue().studentId()).isEqualTo(10L);
        assertThat(captor.getValue().responseText()).isEqualTo("42");
    }

    @Test
    void evaluateResolvesSessionAndDelegatesToInteractionService() {
        InteractionDTO expectedDto = dto();
        when(tutorSessionService.current("tutor-1")).thenReturn(session());
        when(interactionService.evaluate(any(InteractionContext.class))).thenReturn(result());
        when(mapper.toDto(result())).thenReturn(expectedDto);

        var response = controller.evaluate(evaluateRequest());

        assertThat(response.getBody()).isEqualTo(expectedDto);
        verify(interactionService).evaluate(any(InteractionContext.class));
    }

    @Test
    void respondBuildsSkippedStudentAnswerWhenSkippedIsTrue() {
        when(tutorSessionService.current("tutor-1")).thenReturn(session());
        when(interactionService.respond(any(InteractionContext.class))).thenReturn(result());
        when(mapper.toDto(result())).thenReturn(dto());

        InteractionRespondRequest skippedRequest = new InteractionRespondRequest("tutor-1", 1,
                "PRACTICE_INSTRUCTION", null, true, 0L, 1, "42", null);

        controller.respond(skippedRequest);

        ArgumentCaptor<InteractionContext> captor = ArgumentCaptor.forClass(InteractionContext.class);
        verify(interactionService).respond(captor.capture());
        assertThat(captor.getValue().skipped()).isTrue();
        assertThat(captor.getValue().responseText()).isEmpty();
    }

    @Test
    void historyDelegatesToInteractionServiceHistoryForStudent() {
        when(interactionService.historyForStudent(10L)).thenReturn(List.of(new InteractionHistory()));

        var response = controller.history(10L);

        assertThat(response.getBody()).hasSize(1);
        verify(interactionService).historyForStudent(10L);
    }

    @Test
    void metricsDelegatesToInteractionServiceMetricsSnapshot() {
        InteractionMetrics.InteractionMetricsSnapshot snapshot =
                new InteractionMetrics.InteractionMetricsSnapshot(1, 4, 2, 1, 1, 0, 0, 0.7, 0.5);
        when(interactionService.metricsSnapshot()).thenReturn(snapshot);

        var response = controller.metrics();

        assertThat(response.getBody()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToInteractionServiceStatistics() {
        InteractionStatistics statistics = new InteractionStatistics(0, 0.0, Map.of());
        when(interactionService.statistics()).thenReturn(statistics);

        var response = controller.statistics();

        assertThat(response.getBody()).isSameAs(statistics);
    }
}
