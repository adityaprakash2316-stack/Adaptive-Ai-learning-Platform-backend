package com.smart.tutor.controller;

import com.smart.tutor.model.PlanningAudit;
import com.smart.tutor.model.PlanningHistory;
import com.smart.tutor.planning.ExecutionPlanningService;
import com.smart.tutor.planning.PlanningAuditService;
import com.smart.tutor.planning.PlanningBlueprint;
import com.smart.tutor.planning.PlanningConfidence;
import com.smart.tutor.planning.PlanningExplanation;
import com.smart.tutor.planning.PlanningHistoryService;
import com.smart.tutor.planning.PlanningMapper;
import com.smart.tutor.planning.PlanningMetrics;
import com.smart.tutor.planning.PlanningMetricsService;
import com.smart.tutor.planning.PlanningProfile;
import com.smart.tutor.planning.PlanningSequence;
import com.smart.tutor.planning.PlanningStatistics;
import com.smart.tutor.planning.PlanningStep;
import com.smart.tutor.planning.PlanningSummary;
import com.smart.tutor.planning.dto.PlanningCreateRequest;
import com.smart.tutor.planning.dto.PlanningDTO;
import com.smart.tutor.strategy.StrategyResult;
import com.smart.tutor.strategy.StrategyType;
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
 * Unit tests for {@link PlanningController}.
 *
 * <p>Every collaborator is mocked -- this test verifies request/response wiring and delegation
 * only, mirroring the unit-test half of {@code StrategyControllerTest} (the {@code
 * PlanningControllerIT} counterpart in this batch exercises the same endpoints through a real
 * {@code MockMvc} request/JSON round trip instead).
 */
@ExtendWith(MockitoExtension.class)
class PlanningControllerTest {

    @Mock
    private ExecutionPlanningService executionPlanningService;

    @Mock
    private PlanningMapper mapper;

    @Mock
    private PlanningHistoryService historyService;

    @Mock
    private PlanningAuditService auditService;

    @Mock
    private PlanningMetricsService metricsService;

    private PlanningController controller;

    @BeforeEach
    void setUp() {
        controller = new PlanningController(executionPlanningService, mapper, historyService, auditService, metricsService);
    }

    private PlanningCreateRequest sampleRequest() {
        return new PlanningCreateRequest(
                "strategy-1", 10L, 20L, "diag-1", "VISUAL_LEARNING",
                0.8, true, 0.8, "reason", List.of(), LocalDateTime.now());
    }

    private PlanningBlueprint sampleBlueprint() {
        PlanningSequence flow = new PlanningSequence(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Introduce Concept", "desc")));
        return new PlanningBlueprint(
                "plan-1", 10L, 20L, "strategy-1", StrategyType.VISUAL_LEARNING,
                new PlanningConfidence(0.8, 0.8, 1.0), flow, PlanningProfile.DifficultyProgression.GENTLE,
                null, null, null, PlanningSummary.of("headline", List.of()),
                PlanningExplanation.of(List.of()), LocalDateTime.now());
    }

    @Test
    void createDelegatesToServiceAndMapsResultToDto() {
        PlanningBlueprint blueprint = sampleBlueprint();
        PlanningDTO dto = new PlanningDTO(
                "plan-1", 10L, 20L, "strategy-1", "VISUAL_LEARNING", 0.8, true, "GENTLE",
                List.of(), null, null, null, "headline", List.of(), LocalDateTime.now());
        when(executionPlanningService.plan(any(StrategyResult.class))).thenReturn(blueprint);
        when(mapper.toDto(blueprint)).thenReturn(dto);

        var response = controller.create(sampleRequest());

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(dto);

        ArgumentCaptor<StrategyResult> captor = ArgumentCaptor.forClass(StrategyResult.class);
        verify(executionPlanningService).plan(captor.capture());
        assertThat(captor.getValue().strategyId()).isEqualTo("strategy-1");
        assertThat(captor.getValue().studentId()).isEqualTo(10L);
        assertThat(captor.getValue().selectedStrategy()).isEqualTo(StrategyType.VISUAL_LEARNING);
    }

    @Test
    void historyDelegatesToHistoryServiceForStudent() {
        when(historyService.forStudent(10L)).thenReturn(List.of(new PlanningHistory()));

        var response = controller.history(10L);

        assertThat(response.getBody()).hasSize(1);
        verify(historyService).forStudent(10L);
    }

    @Test
    void metricsDelegatesToMetricsService() {
        PlanningMetrics.PlanningMetricsSnapshot snapshot =
                new PlanningMetrics.PlanningMetricsSnapshot(1, 0, 0.8, Map.of());
        when(metricsService.metrics()).thenReturn(snapshot);

        var response = controller.metrics();

        assertThat(response.getBody()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToMetricsService() {
        PlanningStatistics statistics = PlanningStatistics.empty();
        when(metricsService.statistics()).thenReturn(statistics);

        var response = controller.statistics();

        assertThat(response.getBody()).isSameAs(statistics);
    }

    @Test
    void auditWithoutParamsReturnsRecent() {
        when(auditService.recent()).thenReturn(List.of(new PlanningAudit()));

        var response = controller.audit(null, null);

        assertThat(response.getBody()).hasSize(1);
        verify(auditService).recent();
    }

    @Test
    void auditWithStudentIdDelegatesToForStudent() {
        when(auditService.forStudent(10L)).thenReturn(List.of(new PlanningAudit()));

        var response = controller.audit(10L, null);

        assertThat(response.getBody()).hasSize(1);
        verify(auditService).forStudent(10L);
    }

    @Test
    void auditWithSessionIdDelegatesToForSession() {
        when(auditService.forSession(20L)).thenReturn(List.of(new PlanningAudit()));

        var response = controller.audit(null, 20L);

        assertThat(response.getBody()).hasSize(1);
        verify(auditService).forSession(20L);
    }
}
