package com.smart.tutor.controller;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.DecisionContextService;
import com.smart.tutor.decisioncontext.RawMaterials;
import com.smart.tutor.model.ReasoningAudit;
import com.smart.tutor.model.ReasoningHistory;
import com.smart.tutor.reasoning.ReasoningAuditService;
import com.smart.tutor.reasoning.ReasoningHistoryService;
import com.smart.tutor.reasoning.ReasoningMapper;
import com.smart.tutor.reasoning.ReasoningMetrics;
import com.smart.tutor.reasoning.ReasoningMetricsService;
import com.smart.tutor.reasoning.ReasoningResult;
import com.smart.tutor.reasoning.ReasoningService;
import com.smart.tutor.reasoning.ReasoningStatistics;
import com.smart.tutor.reasoning.dto.ReasoningAnalyzeRequest;
import com.smart.tutor.reasoning.dto.ReasoningDTO;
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
 * Reasoning Controller tests (Chapter 9B).
 *
 * Plain Mockito-based unit tests (no Spring context) -- matches this
 * codebase's existing test style (see {@code SnapshotServiceTest}):
 * every collaborator the controller depends on is mocked, so these
 * tests verify only the controller's own routing/delegation logic, not
 * any collaborator's internals (those are covered by their own test
 * classes).
 */
class ReasoningControllerTest {

    private DecisionContextService decisionContextService;
    private ReasoningService reasoningService;
    private ReasoningMapper mapper;
    private ReasoningHistoryService historyService;
    private ReasoningAuditService auditService;
    private ReasoningMetricsService metricsService;
    private ReasoningController controller;

    private final DecisionContextFactory contextFactory = new DecisionContextFactory();

    @BeforeEach
    void setUp() {
        decisionContextService = mock(DecisionContextService.class);
        reasoningService = mock(ReasoningService.class);
        mapper = mock(ReasoningMapper.class);
        historyService = mock(ReasoningHistoryService.class);
        auditService = mock(ReasoningAuditService.class);
        metricsService = mock(ReasoningMetricsService.class);
        controller = new ReasoningController(decisionContextService, reasoningService, mapper,
                historyService, auditService, metricsService);
    }

    private DecisionContext sampleContext(long studentId) {
        RawMaterials raw = new RawMaterials(studentId, null, null, null, null, null, null, null, null, null, null);
        return contextFactory.create(raw);
    }

    @Test
    void analyzeReturns404WhenNoDecisionContextExistsForStudent() {
        when(decisionContextService.latestContextForStudent(99L)).thenReturn(Optional.empty());
        ReasoningAnalyzeRequest request = new ReasoningAnalyzeRequest();
        request.setStudentId(99L);

        ResponseEntity<ReasoningDTO> response = controller.analyze(request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verifyNoInteractions(reasoningService, mapper);
    }

    @Test
    void analyzeRunsReasoningServiceAndMapperWhenContextExists() {
        DecisionContext context = sampleContext(1L);
        ReasoningResult result = mock(ReasoningResult.class);
        ReasoningDTO dto = new ReasoningDTO();

        when(decisionContextService.latestContextForStudent(1L)).thenReturn(Optional.of(context));
        when(reasoningService.analyze(context)).thenReturn(result);
        when(mapper.toDto(result)).thenReturn(dto);

        ReasoningAnalyzeRequest request = new ReasoningAnalyzeRequest();
        request.setStudentId(1L);

        ResponseEntity<ReasoningDTO> response = controller.analyze(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(dto, response.getBody());
        verify(reasoningService, times(1)).analyze(context);
        verify(mapper, times(1)).toDto(result);
    }

    @Test
    void historyDelegatesToHistoryServiceForStudent() {
        ReasoningHistory row = new ReasoningHistory();
        when(historyService.forStudent(5L)).thenReturn(List.of(row));

        List<ReasoningHistory> result = controller.history(5L);

        assertEquals(1, result.size());
        assertSame(row, result.get(0));
        verify(historyService, times(1)).forStudent(5L);
    }

    @Test
    void historyReturnsEmptyListWhenNoneRecorded() {
        when(historyService.forStudent(6L)).thenReturn(List.of());

        List<ReasoningHistory> result = controller.history(6L);

        assertTrue(result.isEmpty());
    }

    @Test
    void metricsDelegatesToMetricsService() {
        ReasoningMetrics.ReasoningMetricsSnapshot snapshot = new ReasoningMetrics.ReasoningMetricsSnapshot(
                3L, 1.0, 0L, 0.5, 0.5, Map.of());
        when(metricsService.metrics()).thenReturn(snapshot);

        ReasoningMetrics.ReasoningMetricsSnapshot result = controller.metrics();

        assertSame(snapshot, result);
        verify(metricsService, times(1)).metrics();
    }

    @Test
    void statisticsDelegatesToMetricsService() {
        ReasoningStatistics stats = ReasoningStatistics.empty();
        when(metricsService.statistics()).thenReturn(stats);

        ReasoningStatistics result = controller.statistics();

        assertSame(stats, result);
        verify(metricsService, times(1)).statistics();
    }

    @Test
    void auditWithStudentIdDelegatesToForStudent() {
        ReasoningAudit row = new ReasoningAudit();
        when(auditService.forStudent(7L)).thenReturn(List.of(row));

        List<ReasoningAudit> result = controller.audit(7L, null);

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
