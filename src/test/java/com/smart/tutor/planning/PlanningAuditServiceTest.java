package com.smart.tutor.planning;

import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.model.PlanningAudit;
import com.smart.tutor.repository.PlanningAuditRepository;
import com.smart.tutor.strategy.StrategyType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link PlanningAuditService}.
 *
 * <p>Verifies {@link PlanningAuditService#record} correctly derives {@code findingCount} and
 * {@code warningFindingCount} from a {@link PlanningExplanation} and maps confidence fields
 * onto the audit row, and that the three read methods delegate to the matching repository
 * finder.
 */
@ExtendWith(MockitoExtension.class)
class PlanningAuditServiceTest {

    @Mock
    private PlanningAuditRepository repository;

    private PlanningAuditService service;

    @BeforeEach
    void setUp() {
        service = new PlanningAuditService(repository);
    }

    private PlanningBlueprint blueprintWith(List<DecisionReason> findings) {
        PlanningSequence flow = new PlanningSequence(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Introduce Concept", "desc"),
                new PlanningStep(2, PlanningStep.StageType.PRACTICE, "Practice", "desc")));
        return new PlanningBlueprint(
                "plan-1", 10L, 20L, "strategy-1", StrategyType.VISUAL_LEARNING,
                new PlanningConfidence(0.7, 0.7, 1.0), flow, PlanningProfile.DifficultyProgression.GENTLE,
                2, null, null, PlanningSummary.of("headline", List.of()),
                PlanningExplanation.of(findings), LocalDateTime.now());
    }

    @Test
    void recordDerivesFindingAndWarningCountsFromExplanation() {
        List<DecisionReason> findings = List.of(
                DecisionReason.info("PLAN_CREATED", "created"),
                DecisionReason.warning("PLAN_UNRELIABLE_STRATEGY", "unreliable"));
        when(repository.save(any(PlanningAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PlanningAudit audit = service.record(blueprintWith(findings));

        assertThat(audit.getBlueprintId()).isEqualTo("plan-1");
        assertThat(audit.getStrategyId()).isEqualTo("strategy-1");
        assertThat(audit.getStudentId()).isEqualTo(10L);
        assertThat(audit.getSessionId()).isEqualTo(20L);
        assertThat(audit.getFindingCount()).isEqualTo(2);
        assertThat(audit.getWarningFindingCount()).isEqualTo(1);
        assertThat(audit.getStageCount()).isEqualTo(2);
        assertThat(audit.getConfidenceOverall()).isEqualTo(0.7);
        assertThat(audit.getSequenceCompleteness()).isEqualTo(1.0);

        ArgumentCaptor<PlanningAudit> captor = ArgumentCaptor.forClass(PlanningAudit.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(audit);
    }

    @Test
    void recordWithNoWarningsHasZeroWarningCount() {
        when(repository.save(any(PlanningAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PlanningAudit audit = service.record(blueprintWith(List.of(DecisionReason.info("PLAN_CREATED", "created"))));

        assertThat(audit.getWarningFindingCount()).isZero();
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(new PlanningAudit()));

        assertThat(service.forStudent(10L)).hasSize(1);
    }

    @Test
    void forSessionDelegatesToRepository() {
        when(repository.findBySessionIdOrderByCreatedAtDesc(20L)).thenReturn(List.of(new PlanningAudit()));

        assertThat(service.forSession(20L)).hasSize(1);
    }

    @Test
    void recentDelegatesToRepository() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new PlanningAudit()));

        assertThat(service.recent()).hasSize(1);
    }
}
