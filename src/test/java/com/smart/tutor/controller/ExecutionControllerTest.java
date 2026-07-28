package com.smart.tutor.controller;

import com.smart.tutor.execution.ExecutionAuditService;
import com.smart.tutor.execution.ExecutionHistoryService;
import com.smart.tutor.execution.ExecutionMapper;
import com.smart.tutor.execution.ExecutionMetrics;
import com.smart.tutor.execution.ExecutionPlan;
import com.smart.tutor.execution.ExecutionPlanService;
import com.smart.tutor.execution.ExecutionStatistics;
import com.smart.tutor.execution.dto.ExecutionDTO;
import com.smart.tutor.execution.dto.ExecutionGenerateRequest;
import com.smart.tutor.model.ExecutionAudit;
import com.smart.tutor.model.ExecutionHistory;
import com.smart.tutor.planning.PlanningBlueprint;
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
 * Unit tests for {@link ExecutionController}.
 *
 * <p>Every collaborator is mocked -- this test verifies request/response wiring and delegation
 * only, mirroring the unit-test half of {@code PlanningControllerTest} (the {@code
 * ExecutionControllerIT} counterpart in this batch exercises the same endpoints through a real
 * {@code MockMvc} request/JSON round trip instead).
 */
@ExtendWith(MockitoExtension.class)
class ExecutionControllerTest {

    @Mock
    private ExecutionPlanService executionPlanService;

    @Mock
    private ExecutionMapper mapper;

    @Mock
    private ExecutionHistoryService historyService;

    @Mock
    private ExecutionAuditService auditService;

    @Mock
    private ExecutionMetrics metrics;

    private ExecutionController controller;

    @BeforeEach
    void setUp() {
        controller = new ExecutionController(executionPlanService, mapper, historyService, auditService, metrics);
    }

    private ExecutionGenerateRequest sampleRequest() {
        return new ExecutionGenerateRequest(
                "plan-1", 10L, 20L, "strategy-1", "VISUAL_LEARNING",
                0.8, 0.8, 1.0,
                List.of(new ExecutionGenerateRequest.StepView(1, "INTRODUCTION", "Introduce Concept", "desc")),
                "GENTLE", null, null, null, "headline", List.of(), LocalDateTime.now());
    }

    private ExecutionPlan samplePlan() {
        return new ExecutionPlan(
                "exec-1", "plan-1", 10L, 20L, List.of(), List.of(),
                new com.smart.tutor.execution.ExecutionConfidence(0.8, 0.8, 1.0),
                com.smart.tutor.execution.ExecutionSummary.of("headline", List.of()),
                com.smart.tutor.execution.ExecutionExplanation.of(List.of()),
                new com.smart.tutor.execution.ExecutionValidation(true, List.of(), 0),
                10, LocalDateTime.now());
    }

    @Test
    void generateDelegatesToServiceAndMapsResultToDto() {
        ExecutionPlan plan = samplePlan();
        ExecutionDTO dto = new ExecutionDTO(
                "exec-1", "plan-1", 10L, 20L, List.of(), List.of(), 0.8, true, 1.0,
                true, List.of(), "headline", List.of(), 10, LocalDateTime.now());
        when(executionPlanService.generate(any(PlanningBlueprint.class))).thenReturn(plan);
        when(mapper.toDto(plan)).thenReturn(dto);

        var response = controller.generate(sampleRequest());

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(dto);

        ArgumentCaptor<PlanningBlueprint> captor = ArgumentCaptor.forClass(PlanningBlueprint.class);
        verify(executionPlanService).generate(captor.capture());
        assertThat(captor.getValue().blueprintId()).isEqualTo("plan-1");
        assertThat(captor.getValue().studentId()).isEqualTo(10L);
        assertThat(captor.getValue().strategyId()).isEqualTo("strategy-1");
    }

    @Test
    void historyDelegatesToHistoryServiceForStudent() {
        when(historyService.forStudent(10L)).thenReturn(List.of(new ExecutionHistory()));

        var response = controller.history(10L);

        assertThat(response.getBody()).hasSize(1);
        verify(historyService).forStudent(10L);
    }

    @Test
    void metricsDelegatesToMetricsSnapshot() {
        ExecutionMetrics.ExecutionMetricsSnapshot snapshot =
                new ExecutionMetrics.ExecutionMetricsSnapshot(1, 0, 0.8, 1, 0);
        when(metrics.snapshot()).thenReturn(snapshot);

        var response = controller.metrics();

        assertThat(response.getBody()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToHistoryServiceStatistics() {
        ExecutionStatistics statistics = ExecutionStatistics.empty();
        when(historyService.statistics()).thenReturn(statistics);

        var response = controller.statistics();

        assertThat(response.getBody()).isSameAs(statistics);
    }

    @Test
    void auditWithoutParamsReturnsRecent() {
        when(auditService.recent()).thenReturn(List.of(new ExecutionAudit()));

        var response = controller.audit(null, null);

        assertThat(response.getBody()).hasSize(1);
        verify(auditService).recent();
    }

    @Test
    void auditWithStudentIdDelegatesToForStudent() {
        when(auditService.forStudent(10L)).thenReturn(List.of(new ExecutionAudit()));

        var response = controller.audit(10L, null);

        assertThat(response.getBody()).hasSize(1);
        verify(auditService).forStudent(10L);
    }

    @Test
    void auditWithSessionIdDelegatesToForSession() {
        when(auditService.forSession(20L)).thenReturn(List.of(new ExecutionAudit()));

        var response = controller.audit(null, 20L);

        assertThat(response.getBody()).hasSize(1);
        verify(auditService).forSession(20L);
    }
}
