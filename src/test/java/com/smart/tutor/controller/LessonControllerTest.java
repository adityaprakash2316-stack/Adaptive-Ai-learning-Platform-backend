package com.smart.tutor.controller;

import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorSessionService;
import com.smart.tutor.adaptive.TutorState;
import com.smart.tutor.lesson.LessonContent;
import com.smart.tutor.lesson.LessonContent.LessonType;
import com.smart.tutor.lesson.LessonDeliveryService;
import com.smart.tutor.lesson.LessonExplanation;
import com.smart.tutor.lesson.LessonMapper;
import com.smart.tutor.lesson.LessonMetrics;
import com.smart.tutor.lesson.LessonModule;
import com.smart.tutor.lesson.LessonStatistics;
import com.smart.tutor.lesson.dto.LessonDTO;
import com.smart.tutor.lesson.dto.LessonNextRequest;
import com.smart.tutor.lesson.dto.LessonRenderRequest;
import com.smart.tutor.model.LessonHistory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link LessonController} (Chapter 10C -- Lesson Delivery Engine, "Controller
 * Tests" category from the chapter brief's TESTING section).
 *
 * <p>Every collaborator is mocked -- this test verifies request/response wiring and delegation
 * only, mirroring the unit-test half of {@code ConversationControllerTest} from Chapter 10B (the
 * {@code LessonControllerIT} counterpart in this batch exercises the same endpoints through a
 * real {@code MockMvc} request/JSON round trip instead).
 */
@ExtendWith(MockitoExtension.class)
class LessonControllerTest {

    @Mock
    private LessonDeliveryService lessonDeliveryService;

    @Mock
    private LessonMapper mapper;

    @Mock
    private TutorSessionService tutorSessionService;

    private LessonController controller;

    @BeforeEach
    void setUp() {
        controller = new LessonController(lessonDeliveryService, mapper, tutorSessionService);
    }

    private TutorSession session() {
        TutorContext.StepSnapshot step = new TutorContext.StepSnapshot(
                1, "INTRODUCTION", "OPENING", "description", "objective", "outcome", 5);
        TutorContext context = new TutorContext(
                "exec-1", "plan-1", 10L, 20L, List.of(step), Set.of(), Set.of(), 10, LocalDateTime.now());
        TutorState state = TutorState.initial(1);
        return new TutorSession("tutor-1", 10L, 20L, context, state, List.of(),
                LocalDateTime.now(), LocalDateTime.now());
    }

    private LessonContent content() {
        LessonModule module = new LessonModule("objective", LessonExplanation.empty(), List.of(),
                List.of(), List.of(), "practice", 5, "STANDARD", "outcome");
        return LessonContent.of("lesson-tutor-1-1", LessonType.CONCEPT_INTRODUCTION, 1, module, 10L, 20L);
    }

    private LessonDTO dto() {
        return new LessonDTO("lesson-tutor-1-1", 10L, 20L, "CONCEPT_INTRODUCTION", 1, "objective",
                "explanation", List.of(), List.of(), List.of(), "practice", 5, "STANDARD", "outcome",
                LocalDateTime.now());
    }

    @Test
    void renderResolvesSessionAndDelegatesToLessonDeliveryService() {
        TutorSession session = session();
        LessonContent content = content();
        LessonDTO dto = dto();
        when(tutorSessionService.current("tutor-1")).thenReturn(session);
        when(lessonDeliveryService.render(session)).thenReturn(content);
        when(mapper.toDto(content)).thenReturn(dto);

        var result = controller.render(new LessonRenderRequest("tutor-1"));

        assertThat(result.getStatusCode().value()).isEqualTo(200);
        assertThat(result.getBody()).isEqualTo(dto);
        verify(lessonDeliveryService).render(session);
    }

    @Test
    void nextResolvesSessionAndDelegatesToLessonDeliveryService() {
        TutorSession session = session();
        LessonContent content = content();
        LessonDTO dto = dto();
        when(tutorSessionService.current("tutor-1")).thenReturn(session);
        when(lessonDeliveryService.next(session)).thenReturn(content);
        when(mapper.toDto(content)).thenReturn(dto);

        var result = controller.next(new LessonNextRequest("tutor-1"));

        assertThat(result.getBody()).isEqualTo(dto);
        verify(lessonDeliveryService).next(session);
    }

    @Test
    void historyDelegatesToLessonDeliveryServiceHistoryForStudent() {
        when(lessonDeliveryService.historyForStudent(10L)).thenReturn(List.of(new LessonHistory()));

        var result = controller.history(10L);

        assertThat(result.getBody()).hasSize(1);
        verify(lessonDeliveryService).historyForStudent(10L);
    }

    @Test
    void metricsDelegatesToLessonDeliveryServiceMetricsSnapshot() {
        LessonMetrics.LessonMetricsSnapshot snapshot =
                new LessonMetrics.LessonMetricsSnapshot(1, 2, 0, 0.0);
        when(lessonDeliveryService.metricsSnapshot()).thenReturn(snapshot);

        var result = controller.metrics();

        assertThat(result.getBody()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToLessonDeliveryServiceStatistics() {
        LessonStatistics statistics = new LessonStatistics(0, 0.0, Map.of());
        when(lessonDeliveryService.statistics()).thenReturn(statistics);

        var result = controller.statistics();

        assertThat(result.getBody()).isSameAs(statistics);
    }
}
