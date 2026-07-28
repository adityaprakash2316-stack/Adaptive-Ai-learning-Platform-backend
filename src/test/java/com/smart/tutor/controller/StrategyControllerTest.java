package com.smart.tutor.controller;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.DecisionContextService;
import com.smart.tutor.decisioncontext.RawMaterials;
import com.smart.tutor.diagnosis.LearningDiagnosisResult;
import com.smart.tutor.diagnosis.LearningDiagnosisService;
import com.smart.tutor.model.StrategyAudit;
import com.smart.tutor.model.StrategyHistory;
import com.smart.tutor.reasoning.ReasoningResult;
import com.smart.tutor.reasoning.ReasoningService;
import com.smart.tutor.strategy.StrategyAuditService;
import com.smart.tutor.strategy.StrategyHistoryService;
import com.smart.tutor.strategy.StrategyMapper;
import com.smart.tutor.strategy.StrategyMetrics;
import com.smart.tutor.strategy.StrategyMetricsService;
import com.smart.tutor.strategy.StrategyResult;
import com.smart.tutor.strategy.StrategySelectionService;
import com.smart.tutor.strategy.StrategyStatistics;
import com.smart.tutor.strategy.dto.StrategyDTO;
import com.smart.tutor.strategy.dto.StrategySelectRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Strategy Controller tests (Chapter 9D).
 *
 * Plain Mockito-based unit tests (no Spring context) -- matches this
 * codebase's existing test style, mirroring {@code
 * LearningDiagnosisControllerTest}: every collaborator the controller
 * depends on is mocked, so these tests verify only the controller's own
 * routing/delegation logic.
 */
class StrategyControllerTest {

    private DecisionContextService decisionContextService;
    private ReasoningService reasoningService;
    private LearningDiagnosisService diagnosisService;
    private StrategySelectionService selectionService;
    private StrategyMapper mapper;
    private StrategyHistoryService historyService;
    private StrategyAuditService auditService;
    private StrategyMetricsService metricsService;
    private StrategyController controller;

    private final DecisionContextFactory contextFactory = new DecisionContextFactory();

    @BeforeEach
    void setUp() {
        decisionContextService = mock(DecisionContextService.class);
        reasoningService = mock(ReasoningService.class);
        diagnosisService = mock(LearningDiagnosisService.class);
        selectionService = mock(StrategySelectionService.class);
        mapper = mock(StrategyMapper.class);
        historyService = mock(StrategyHistoryService.class);
        auditService = mock(StrategyAuditService.class);
        metricsService = mock(StrategyMetricsService.class);
        controller = new StrategyController(decisionContextService, reasoningService, diagnosisService,
                selectionService, mapper, historyService, auditService, metricsService);
    }

    private DecisionContext sampleContext(long studentId) {
        RawMaterials raw = new RawMaterials(studentId, null, null, null, null, null, null, null, null, null, null);
        return contextFactory.create(raw);
    }

    @Test
    void selectReturns404WhenNoDecisionContextExistsForStudent() {
        when(decisionContextService.latestContextForStudent(99L)).thenReturn(Optional.empty());
        StrategySelectRequest request = new StrategySelectRequest();
        request.setStudentId(99L);

        ResponseEntity<StrategyDTO> response = controller.select(request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verifyNoInteractions(reasoningService, diagnosisService, selectionService, mapper);
    }

    @Test
    void selectRunsReasoningDiagnosisAndSelectionServicesWhenContextExists() {
        DecisionContext context = sampleContext(1L);
        ReasoningResult reasoningResult = mock(ReasoningResult.class);
        LearningDiagnosisResult diagnosisResult = mock(LearningDiagnosisResult.class);
        StrategyResult strategyResult = mock(StrategyResult.class);
        StrategyDTO dto = new StrategyDTO();

        when(decisionContextService.latestContextForStudent(1L)).thenReturn(Optional.of(context));
        when(reasoningService.analyze(context)).thenReturn(reasoningResult);
        when(diagnosisService.diagnose(reasoningResult)).thenReturn(diagnosisResult);
        when(selectionService.select(diagnosisResult)).thenReturn(strategyResult);
        when(mapper.toDto(strategyResult)).thenReturn(dto);

        StrategySelectRequest request = new StrategySelectRequest();
        request.setStudentId(1L);

        ResponseEntity<StrategyDTO> response = controller.select(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(dto, response.getBody());
        verify(reasoningService, times(1)).analyze(context);
        verify(diagnosisService, times(1)).diagnose(reasoningResult);
        verify(selectionService, times(1)).select(diagnosisResult);
        verify(mapper, times(1)).toDto(strategyResult);
    }

    @Test
    void historyDelegatesToHistoryServiceForStudent() {
        StrategyHistory row = new StrategyHistory();
        when(historyService.forStudent(5L)).thenReturn(List.of(row));

        List<StrategyHistory> result = controller.history(5L);

        assertEquals(1, result.size());
        assertSame(row, result.get(0));
        verify(historyService, times(1)).forStudent(5L);
    }

    @Test
    void historyReturnsEmptyListWhenNoneRecorded() {
        when(historyService.forStudent(6L)).thenReturn(List.of());

        List<StrategyHistory> result = controller.history(6L);

        assertTrue(result.isEmpty());
    }

    @Test
    void metricsDelegatesToMetricsService() {
        StrategyMetrics.StrategyMetricsSnapshot snapshot =
                new StrategyMetrics.StrategyMetricsSnapshot(3L, 1.0, 0L, 0.5, 0.5, Map.of());
        when(metricsService.metrics()).thenReturn(snapshot);

        StrategyMetrics.StrategyMetricsSnapshot result = controller.metrics();

        assertSame(snapshot, result);
        verify(metricsService, times(1)).metrics();
    }

    @Test
    void statisticsDelegatesToMetricsService() {
        StrategyStatistics stats = StrategyStatistics.empty();
        when(metricsService.statistics()).thenReturn(stats);

        StrategyStatistics result = controller.statistics();

        assertSame(stats, result);
        verify(metricsService, times(1)).statistics();
    }

    @Test
    void auditWithStudentIdDelegatesToForStudent() {
        StrategyAudit row = new StrategyAudit();
        when(auditService.forStudent(7L)).thenReturn(List.of(row));

        List<StrategyAudit> result = controller.audit(7L, null);

        assertEquals(1, result.size());
        verify(auditService, times(1)).forStudent(7L);
        verify(auditService, never()).forSession(any());
        verify(auditService, never()).recent();
    }

    @Test
    void auditWithSessionIdDelegatesToForSessionWhenStudentIdAbsent() {
        when(auditService.forSession(8L)).thenReturn(List.of());

        controller.audit(null, 8L);

        verify(auditService, times(1)).forSession(8L);
        verify(auditService, never()).forStudent(any());
        verify(auditService, never()).recent();
    }

    @Test
    void auditWithNeitherParamDelegatesToRecent() {
        when(auditService.recent()).thenReturn(List.of());

        controller.audit(null, null);

        verify(auditService, times(1)).recent();
        verify(auditService, never()).forStudent(any());
        verify(auditService, never()).forSession(any());
    }

    @Test
    void auditPrefersStudentIdWhenBothParamsGiven() {
        when(auditService.forStudent(1L)).thenReturn(List.of());

        controller.audit(1L, 2L);

        verify(auditService, times(1)).forStudent(1L);
        verify(auditService, never()).forSession(any());
    }
}
