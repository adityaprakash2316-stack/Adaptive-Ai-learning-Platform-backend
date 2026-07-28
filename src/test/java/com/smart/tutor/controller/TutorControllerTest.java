package com.smart.tutor.controller;

import com.smart.tutor.adaptive.AdaptiveTutorService;
import com.smart.tutor.adaptive.TutorMapper;
import com.smart.tutor.adaptive.TutorMetrics;
import com.smart.tutor.adaptive.TutorMetricsService;
import com.smart.tutor.adaptive.TutorResponse;
import com.smart.tutor.adaptive.TutorResult;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorSessionService;
import com.smart.tutor.adaptive.TutorStatistics;
import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.adaptive.dto.TutorDTO;
import com.smart.tutor.adaptive.dto.TutorSessionActionRequest;
import com.smart.tutor.adaptive.dto.TutorStartRequest;
import com.smart.tutor.execution.ExecutionPlan;
import com.smart.tutor.model.TutorHistory;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link TutorController}.
 *
 * <p>Every collaborator is mocked -- this test verifies request/response wiring and delegation
 * only, mirroring the unit-test half of {@code ExecutionControllerTest} (the {@code
 * TutorControllerIT} counterpart in this batch exercises the same endpoints through a real
 * {@code MockMvc} request/JSON round trip instead).
 */
@ExtendWith(MockitoExtension.class)
class TutorControllerTest {

    @Mock
    private AdaptiveTutorService adaptiveTutorService;

    @Mock
    private TutorMapper mapper;

    @Mock
    private TutorSessionService sessionService;

    @Mock
    private TutorMetricsService metricsService;

    private TutorController controller;

    @BeforeEach
    void setUp() {
        controller = new TutorController(adaptiveTutorService, mapper, sessionService, metricsService);
    }

    private TutorStartRequest.StepView stepView(int number) {
        return new TutorStartRequest.StepView(
                number, "INTRODUCTION", "description", "objective", "outcome", 5, List.of(), "MEDIUM");
    }

    private TutorStartRequest startRequest() {
        return new TutorStartRequest(
                "exec-1", "plan-1", 10L, 20L,
                List.of(stepView(1)), List.of(), 10, LocalDateTime.now());
    }

    private TutorResult sampleResult() {
        return new TutorResult(
                "tutor-1", 1, TutorStatus.RUNNING,
                TutorResponse.forStep("tutor-1", null, false, false, TutorStatus.RUNNING),
                0.0, 0.0, "objective", LocalDateTime.now(), 10L);
    }

    private TutorDTO sampleDto() {
        return new TutorDTO(
                "tutor-1", 10L, 1, "RUNNING", "INTRODUCTION", "OPENING", "objective",
                "description", false, false, 0.0, 0.0, LocalDateTime.now());
    }

    @Test
    void startDelegatesToServiceAndMapsResultToDto() {
        TutorResult result = sampleResult();
        TutorDTO dto = sampleDto();
        when(adaptiveTutorService.start(any(ExecutionPlan.class), eq(10L))).thenReturn(result);
        when(mapper.toDto(result)).thenReturn(dto);

        var response = controller.start(startRequest());

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(dto);

        ArgumentCaptor<ExecutionPlan> captor = ArgumentCaptor.forClass(ExecutionPlan.class);
        verify(adaptiveTutorService).start(captor.capture(), eq(10L));
        assertThat(captor.getValue().executionPlanId()).isEqualTo("exec-1");
        assertThat(captor.getValue().blueprintId()).isEqualTo("plan-1");
        assertThat(captor.getValue().studentId()).isEqualTo(10L);
        assertThat(captor.getValue().steps()).hasSize(1);
    }

    @Test
    void pauseDelegatesToServiceWithSessionId() {
        TutorResult result = sampleResult();
        TutorDTO dto = sampleDto();
        when(adaptiveTutorService.pause("tutor-1")).thenReturn(result);
        when(mapper.toDto(result)).thenReturn(dto);

        var response = controller.pause(new TutorSessionActionRequest("tutor-1"));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(dto);
        verify(adaptiveTutorService).pause("tutor-1");
    }

    @Test
    void resumeDelegatesToServiceWithSessionId() {
        TutorResult result = sampleResult();
        TutorDTO dto = sampleDto();
        when(adaptiveTutorService.resume("tutor-1")).thenReturn(result);
        when(mapper.toDto(result)).thenReturn(dto);

        var response = controller.resume(new TutorSessionActionRequest("tutor-1"));

        assertThat(response.getBody()).isEqualTo(dto);
        verify(adaptiveTutorService).resume("tutor-1");
    }

    @Test
    void endDelegatesToServiceWithSessionId() {
        TutorResult result = sampleResult();
        TutorDTO dto = sampleDto();
        when(adaptiveTutorService.end("tutor-1")).thenReturn(result);
        when(mapper.toDto(result)).thenReturn(dto);

        var response = controller.end(new TutorSessionActionRequest("tutor-1"));

        assertThat(response.getBody()).isEqualTo(dto);
        verify(adaptiveTutorService).end("tutor-1");
    }

    @Test
    void sessionDelegatesToSessionServiceCurrent() {
        com.smart.tutor.adaptive.TutorContext context = new com.smart.tutor.adaptive.TutorContext(
                "exec-1", "plan-1", 10L, 20L, List.of(), java.util.Set.of(), java.util.Set.of(), 10,
                LocalDateTime.now());
        com.smart.tutor.adaptive.TutorState state = com.smart.tutor.adaptive.TutorState.initial(0);
        TutorSession session = new TutorSession(
                "tutor-1", 10L, 20L, context, state, List.of(), LocalDateTime.now(), LocalDateTime.now());
        TutorDTO dto = sampleDto();
        when(sessionService.current("tutor-1")).thenReturn(session);
        when(mapper.toDto(session)).thenReturn(dto);

        var response = controller.session("tutor-1");

        assertThat(response.getBody()).isEqualTo(dto);
        verify(sessionService).current("tutor-1");
    }

    @Test
    void historyDelegatesToSessionServiceHistoryFor() {
        when(sessionService.historyFor(10L)).thenReturn(List.of(new TutorHistory()));

        var response = controller.history(10L);

        assertThat(response.getBody()).hasSize(1);
        verify(sessionService).historyFor(10L);
    }

    @Test
    void metricsDelegatesToMetricsServiceSnapshot() {
        TutorMetrics.TutorMetricsSnapshot snapshot = new TutorMetrics.TutorMetricsSnapshot(1, 0, 0, 0, 0.0);
        when(metricsService.metrics()).thenReturn(snapshot);

        var response = controller.metrics();

        assertThat(response.getBody()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToMetricsServiceStatistics() {
        TutorStatistics statistics = new TutorStatistics(0, 0.0, Map.of());
        when(metricsService.statistics()).thenReturn(statistics);

        var response = controller.statistics();

        assertThat(response.getBody()).isSameAs(statistics);
    }
}
