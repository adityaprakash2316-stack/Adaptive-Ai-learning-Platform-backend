package com.smart.tutor.controller;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.DecisionContextService;
import com.smart.tutor.decisioncontext.RawMaterials;
import com.smart.tutor.diagnosis.LearningDiagnosisAuditService;
import com.smart.tutor.diagnosis.LearningDiagnosisHistoryService;
import com.smart.tutor.diagnosis.LearningDiagnosisMapper;
import com.smart.tutor.diagnosis.LearningDiagnosisMetrics;
import com.smart.tutor.diagnosis.LearningDiagnosisMetricsService;
import com.smart.tutor.diagnosis.LearningDiagnosisResult;
import com.smart.tutor.diagnosis.LearningDiagnosisService;
import com.smart.tutor.diagnosis.LearningDiagnosisStatistics;
import com.smart.tutor.diagnosis.dto.LearningDiagnosisAnalyzeRequest;
import com.smart.tutor.diagnosis.dto.LearningDiagnosisDTO;
import com.smart.tutor.model.LearningDiagnosisAudit;
import com.smart.tutor.model.LearningDiagnosisHistory;
import com.smart.tutor.reasoning.ReasoningResult;
import com.smart.tutor.reasoning.ReasoningService;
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
 * Learning Diagnosis Controller tests (Chapter 9C).
 *
 * Plain Mockito-based unit tests (no Spring context) -- matches this
 * codebase's existing test style, mirroring {@code
 * ReasoningControllerTest}: every collaborator the controller depends
 * on is mocked, so these tests verify only the controller's own
 * routing/delegation logic.
 */
class LearningDiagnosisControllerTest {

    private DecisionContextService decisionContextService;
    private ReasoningService reasoningService;
    private LearningDiagnosisService diagnosisService;
    private LearningDiagnosisMapper mapper;
    private LearningDiagnosisHistoryService historyService;
    private LearningDiagnosisAuditService auditService;
    private LearningDiagnosisMetricsService metricsService;
    private LearningDiagnosisController controller;

    private final DecisionContextFactory contextFactory = new DecisionContextFactory();

    @BeforeEach
    void setUp() {
        decisionContextService = mock(DecisionContextService.class);
        reasoningService = mock(ReasoningService.class);
        diagnosisService = mock(LearningDiagnosisService.class);
        mapper = mock(LearningDiagnosisMapper.class);
        historyService = mock(LearningDiagnosisHistoryService.class);
        auditService = mock(LearningDiagnosisAuditService.class);
        metricsService = mock(LearningDiagnosisMetricsService.class);
        controller = new LearningDiagnosisController(decisionContextService, reasoningService, diagnosisService,
                mapper, historyService, auditService, metricsService);
    }

    private DecisionContext sampleContext(long studentId) {
        RawMaterials raw = new RawMaterials(studentId, null, null, null, null, null, null, null, null, null, null);
        return contextFactory.create(raw);
    }

    @Test
    void analyzeReturns404WhenNoDecisionContextExistsForStudent() {
        when(decisionContextService.latestContextForStudent(99L)).thenReturn(Optional.empty());
        LearningDiagnosisAnalyzeRequest request = new LearningDiagnosisAnalyzeRequest();
        request.setStudentId(99L);

        ResponseEntity<LearningDiagnosisDTO> response = controller.analyze(request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verifyNoInteractions(reasoningService, diagnosisService, mapper);
    }

    @Test
    void analyzeRunsReasoningServiceDiagnosisServiceAndMapperWhenContextExists() {
        DecisionContext context = sampleContext(1L);
        ReasoningResult reasoningResult = mock(ReasoningResult.class);
        LearningDiagnosisResult diagnosisResult = mock(LearningDiagnosisResult.class);
        LearningDiagnosisDTO dto = new LearningDiagnosisDTO();

        when(decisionContextService.latestContextForStudent(1L)).thenReturn(Optional.of(context));
        when(reasoningService.analyze(context)).thenReturn(reasoningResult);
        when(diagnosisService.diagnose(reasoningResult)).thenReturn(diagnosisResult);
        when(mapper.toDto(diagnosisResult)).thenReturn(dto);

        LearningDiagnosisAnalyzeRequest request = new LearningDiagnosisAnalyzeRequest();
        request.setStudentId(1L);

        ResponseEntity<LearningDiagnosisDTO> response = controller.analyze(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(dto, response.getBody());
        verify(reasoningService, times(1)).analyze(context);
        verify(diagnosisService, times(1)).diagnose(reasoningResult);
        verify(mapper, times(1)).toDto(diagnosisResult);
    }

    @Test
    void historyDelegatesToHistoryServiceForStudent() {
        LearningDiagnosisHistory row = new LearningDiagnosisHistory();
        when(historyService.forStudent(5L)).thenReturn(List.of(row));

        List<LearningDiagnosisHistory> result = controller.history(5L);

        assertEquals(1, result.size());
        assertSame(row, result.get(0));
        verify(historyService, times(1)).forStudent(5L);
    }

    @Test
    void historyReturnsEmptyListWhenNoneRecorded() {
        when(historyService.forStudent(6L)).thenReturn(List.of());

        List<LearningDiagnosisHistory> result = controller.history(6L);

        assertTrue(result.isEmpty());
    }

    @Test
    void metricsDelegatesToMetricsService() {
        LearningDiagnosisMetrics.LearningDiagnosisMetricsSnapshot snapshot =
                new LearningDiagnosisMetrics.LearningDiagnosisMetricsSnapshot(3L, 1.0, 0L, 0.5, 0.5, Map.of());
        when(metricsService.metrics()).thenReturn(snapshot);

        LearningDiagnosisMetrics.LearningDiagnosisMetricsSnapshot result = controller.metrics();

        assertSame(snapshot, result);
        verify(metricsService, times(1)).metrics();
    }

    @Test
    void statisticsDelegatesToMetricsService() {
        LearningDiagnosisStatistics stats = LearningDiagnosisStatistics.empty();
        when(metricsService.statistics()).thenReturn(stats);

        LearningDiagnosisStatistics result = controller.statistics();

        assertSame(stats, result);
        verify(metricsService, times(1)).statistics();
    }

    @Test
    void auditWithStudentIdDelegatesToForStudent() {
        LearningDiagnosisAudit row = new LearningDiagnosisAudit();
        when(auditService.forStudent(7L)).thenReturn(List.of(row));

        List<LearningDiagnosisAudit> result = controller.audit(7L, null);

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
