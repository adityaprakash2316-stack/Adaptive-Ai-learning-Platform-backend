package com.smart.tutor.execution;

import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.model.ExecutionAudit;
import com.smart.tutor.planning.PlanningBlueprint;
import com.smart.tutor.planning.PlanningConfidence;
import com.smart.tutor.planning.PlanningExplanation;
import com.smart.tutor.planning.PlanningProfile;
import com.smart.tutor.planning.PlanningSequence;
import com.smart.tutor.planning.PlanningStep;
import com.smart.tutor.planning.PlanningSummary;
import com.smart.tutor.repository.ExecutionAuditRepository;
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
 * Unit tests for {@link ExecutionAuditService}.
 *
 * <p>Verifies {@link ExecutionAuditService#record(ExecutionPlan)} correctly derives {@code
 * findingCount} and {@code warningFindingCount} from an {@link ExecutionExplanation} and maps
 * confidence, validation, and step-count fields onto the audit row, and that the three read
 * methods delegate to the matching repository finder -- mirroring {@code
 * PlanningAuditServiceTest} in Chapter 9E.
 */
@ExtendWith(MockitoExtension.class)
class ExecutionAuditServiceTest {

    @Mock
    private ExecutionAuditRepository repository;

    private ExecutionAuditService service;

    @BeforeEach
    void setUp() {
        service = new ExecutionAuditService(repository);
    }

    private PlanningBlueprint blueprint() {
        PlanningSequence flow = new PlanningSequence(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Intro", "desc")));
        return new PlanningBlueprint(
                "plan-1", 10L, 20L, "strategy-1", StrategyType.VISUAL_LEARNING,
                new PlanningConfidence(0.8, 0.8, 1.0), flow, PlanningProfile.DifficultyProgression.GENTLE,
                null, null, null, PlanningSummary.of("headline", List.of()),
                PlanningExplanation.of(List.of()), LocalDateTime.now());
    }

    private ExecutionStep step(int number, ExecutionAction action) {
        return new ExecutionStep(number, action, ExecutionStage.of(action), "desc", "objective", "outcome",
                5, number == 1 ? List.of() : List.of(number - 1), ExecutionStep.Priority.MEDIUM);
    }

    private ExecutionPlan planWith(List<DecisionReason> findings) {
        List<ExecutionStep> steps = List.of(
                step(1, ExecutionAction.INTRODUCTION),
                step(2, ExecutionAction.SESSION_COMPLETION));
        return new ExecutionPlan(
                "exec-1", "plan-1", 10L, 20L, steps, List.of(),
                new ExecutionConfidence(0.75, 0.8, 0.6), ExecutionSummary.of("headline", List.of()),
                ExecutionExplanation.of(findings), new ExecutionValidation(true, List.of(), 2),
                10, LocalDateTime.now());
    }

    @Test
    void recordDerivesFindingAndWarningCountsFromExplanation() {
        List<DecisionReason> findings = List.of(
                DecisionReason.info("EXECUTION_PLAN_CREATED", "created"),
                DecisionReason.warning("EXECUTION_PLAN_LOW_STAGE_COVERAGE", "low coverage"));
        when(repository.save(any(ExecutionAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ExecutionAudit audit = service.record(planWith(findings));

        assertThat(audit.getExecutionPlanId()).isEqualTo("exec-1");
        assertThat(audit.getBlueprintId()).isEqualTo("plan-1");
        assertThat(audit.getStudentId()).isEqualTo(10L);
        assertThat(audit.getSessionId()).isEqualTo(20L);
        assertThat(audit.getFindingCount()).isEqualTo(2);
        assertThat(audit.getWarningFindingCount()).isEqualTo(1);
        assertThat(audit.isValid()).isTrue();
        assertThat(audit.getConfidenceOverall()).isEqualTo(0.75);
        assertThat(audit.getStageCoverage()).isEqualTo(0.6);
        assertThat(audit.getStepCount()).isEqualTo(2);

        ArgumentCaptor<ExecutionAudit> captor = ArgumentCaptor.forClass(ExecutionAudit.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(audit);
    }

    @Test
    void recordWithNoWarningsHasZeroWarningCount() {
        when(repository.save(any(ExecutionAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ExecutionAudit audit = service.record(
                planWith(List.of(DecisionReason.info("EXECUTION_PLAN_CREATED", "created"))));

        assertThat(audit.getWarningFindingCount()).isZero();
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(new ExecutionAudit()));

        assertThat(service.forStudent(10L)).hasSize(1);
    }

    @Test
    void forSessionDelegatesToRepository() {
        when(repository.findBySessionIdOrderByCreatedAtDesc(20L)).thenReturn(List.of(new ExecutionAudit()));

        assertThat(service.forSession(20L)).hasSize(1);
    }

    @Test
    void recentDelegatesToRepository() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new ExecutionAudit()));

        assertThat(service.recent()).hasSize(1);
    }
}
