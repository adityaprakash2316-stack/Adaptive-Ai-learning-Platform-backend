package com.smart.tutor.decisioncontext.pipeline;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextAssembler;
import com.smart.tutor.decisioncontext.DecisionContextAudit;
import com.smart.tutor.decisioncontext.DecisionContextBuilder;
import com.smart.tutor.decisioncontext.DecisionContextCache;
import com.smart.tutor.decisioncontext.DecisionContextMetrics;
import com.smart.tutor.decisioncontext.DecisionValidator;
import com.smart.tutor.decisioncontext.RawMaterials;
import com.smart.tutor.decisioncontext.ValidationReport;
import com.smart.tutor.decisioncontext.health.ContextHealthReport;
import com.smart.tutor.decisioncontext.health.ContextHealthService;
import com.smart.tutor.decisioncontext.observability.ContextObservabilityService;
import com.smart.tutor.decisioncontext.policy.PolicyEvaluationResult;
import com.smart.tutor.decisioncontext.rule.DecisionRuleEngine;
import com.smart.tutor.decisioncontext.rule.RuleEvaluationReport;
import com.smart.tutor.decisioncontext.snapshot.DecisionContextSnapshot;
import com.smart.tutor.decisioncontext.snapshot.SnapshotService;
import com.smart.tutor.decisioncontext.version.ContextVersion;
import com.smart.tutor.decisioncontext.version.ContextVersionService;
import com.smart.tutor.event.DecisionContextCachedEvent;
import com.smart.tutor.event.DecisionContextCreatedEvent;
import com.smart.tutor.event.DecisionContextEventPublisher;
import com.smart.tutor.event.DecisionContextValidatedEvent;
import com.smart.tutor.event.DecisionPolicyEvaluatedEvent;
import com.smart.tutor.event.DecisionRuleEvaluatedEvent;
import com.smart.tutor.prediction.PredictionResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

/**
 * Decision Context Pipeline (Chapter 9A production hardening -- Context
 * Pipeline Orchestrator).
 *
 * "Explicitly orchestrate: Collect -&gt; Assemble -&gt; Validate -&gt; Policy
 * Evaluation -&gt; Rule Evaluation -&gt; Health Check -&gt; Cache -&gt; Audit -&gt;
 * Snapshot -&gt; Return Context. Avoid hidden orchestration inside
 * services." This class is that explicit sequence, with every step's
 * duration measured individually and returned in {@link PipelineResult}.
 *
 * ARCHITECTURAL DECISION -- why this exists alongside {@code
 * DecisionContextService} rather than replacing it: {@code
 * DecisionContextService} is a completed, tested Chapter 9A module (the
 * chapter brief: "Do NOT rewrite completed modules," "Maintain backward
 * compatibility") already wired into {@code DecisionContextController}.
 * Reordering its steps to exactly match the brief's nine-stage pipeline
 * (which also now includes Health Check and Snapshot, neither of which
 * existed before this hardening pass) would mean either breaking that
 * class's existing tests/behavior or duplicating it wastefully. Instead,
 * this class is the new, additive, single explicit entry point for the
 * chapter brief's full nine-step pipeline -- callers that want the
 * complete hardened flow (with health scoring and durable snapshots) use
 * this; {@code DecisionContextService} remains exactly as it was for any
 * existing caller that depends on its current behavior.
 *
 * Cache semantics match {@code DecisionContextService}: a cache hit
 * skips Collect/Assemble entirely, but Validate/Policy/Rule/Health still
 * run fresh against the cached (immutable) DecisionContext, since all
 * four are cheap, pure, side-effect-free reads -- see that class's own
 * javadoc for the full reasoning.
 */
@Service
public class DecisionContextPipeline {

    private final DecisionContextBuilder builder;
    private final DecisionContextAssembler assembler;
    private final DecisionValidator validator;
    private final DecisionRuleEngine ruleEngine;
    private final ContextHealthService healthService;
    private final DecisionContextCache cache;
    private final DecisionContextAudit audit;
    private final SnapshotService snapshotService;
    private final ContextVersionService versionService;
    private final DecisionContextMetrics coreMetrics;
    private final ContextObservabilityService observability;
    private final DecisionContextEventPublisher events;

    public DecisionContextPipeline(DecisionContextBuilder builder, DecisionContextAssembler assembler,
                                    DecisionValidator validator, DecisionRuleEngine ruleEngine,
                                    ContextHealthService healthService, DecisionContextCache cache,
                                    DecisionContextAudit audit, SnapshotService snapshotService,
                                    ContextVersionService versionService, DecisionContextMetrics coreMetrics,
                                    ContextObservabilityService observability, DecisionContextEventPublisher events) {
        this.builder = builder;
        this.assembler = assembler;
        this.validator = validator;
        this.ruleEngine = ruleEngine;
        this.healthService = healthService;
        this.cache = cache;
        this.audit = audit;
        this.snapshotService = snapshotService;
        this.versionService = versionService;
        this.coreMetrics = coreMetrics;
        this.observability = observability;
        this.events = events;
    }

    /** Runs the full nine-step pipeline for one student, optionally scoped to a session, and
     * returns everything it produced along the way. Failures are recorded to observability
     * before being rethrown -- this method does not swallow exceptions or return a partial
     * result silently, since a caller that asked for a validated, health-checked, snapshotted
     * context needs to know unambiguously if any step didn't complete. */
    public PipelineResult run(Long studentId, Long sessionId, PredictionResponse prediction) {
        Map<PipelineStep, Long> stepDurations = new EnumMap<>(PipelineStep.class);
        long pipelineStart = System.nanoTime();

        try {
            String predictionRequestId = prediction == null ? null : prediction.getRequestId();
            String cacheKey = cache.buildKey(studentId, sessionId, predictionRequestId);

            DecisionContext cached = cache.get(cacheKey);
            boolean cacheHit = cached != null;
            DecisionContext context;

            if (cacheHit) {
                context = cached;
                stepDurations.put(PipelineStep.COLLECT, 0L);
                stepDurations.put(PipelineStep.ASSEMBLE, 0L);
            } else {
                long collectStart = System.nanoTime();
                RawMaterials raw = builder.gather(studentId, sessionId, prediction);
                stepDurations.put(PipelineStep.COLLECT, System.nanoTime() - collectStart);

                long assembleStart = System.nanoTime();
                context = assembler.assemble(raw);
                long assembleNanos = System.nanoTime() - assembleStart;
                stepDurations.put(PipelineStep.ASSEMBLE, assembleNanos);

                coreMetrics.recordBuild(stepDurations.get(PipelineStep.COLLECT) + assembleNanos);
                events.publishDecisionContextCreated(new DecisionContextCreatedEvent(
                        context.getMetadata().getContextId(), studentId, sessionId, context.getCurrentTimestamp()));
            }

            long validateStart = System.nanoTime();
            ValidationReport validationReport = validator.validate(context);
            long validateNanos = System.nanoTime() - validateStart;
            stepDurations.put(PipelineStep.VALIDATE, validateNanos);
            coreMetrics.recordValidation(validateNanos, validationReport.findings().size());
            events.publishDecisionContextValidated(new DecisionContextValidatedEvent(
                    context.getMetadata().getContextId(), studentId, sessionId, validationReport.valid(),
                    validationReport.findings().size(), LocalDateTime.now()));

            long policyStart = System.nanoTime();
            PolicyEvaluationResult policyResult = validator.evaluatePolicies(context);
            long policyNanos = System.nanoTime() - policyStart;
            stepDurations.put(PipelineStep.POLICY_EVALUATION, policyNanos);
            observability.recordPolicyEvaluation(policyNanos);
            events.publishDecisionPolicyEvaluated(new DecisionPolicyEvaluatedEvent(
                    context.getMetadata().getContextId(), studentId, sessionId, policyResult.satisfiedPolicies().size(),
                    policyResult.violations().size(), LocalDateTime.now()));

            long ruleStart = System.nanoTime();
            RuleEvaluationReport ruleReport = ruleEngine.evaluate(context);
            long ruleNanos = System.nanoTime() - ruleStart;
            stepDurations.put(PipelineStep.RULE_EVALUATION, ruleNanos);
            coreMetrics.recordRuleEvaluation(ruleReport);
            coreMetrics.recordPredictionConfidence(context.getPredictionConfidence());
            events.publishDecisionRuleEvaluated(new DecisionRuleEvaluatedEvent(
                    context.getMetadata().getContextId(), studentId, sessionId, ruleReport.satisfiedCount(),
                    ruleReport.failedCount(), LocalDateTime.now()));

            long healthStart = System.nanoTime();
            ContextHealthReport healthReport = healthService.evaluate(context);
            long healthNanos = System.nanoTime() - healthStart;
            stepDurations.put(PipelineStep.HEALTH_CHECK, healthNanos);
            observability.recordHealthScore(healthReport.score().overall());
            observability.recordContextSize(context);

            long cacheStepStart = System.nanoTime();
            if (!cacheHit) {
                cache.put(cacheKey, context);
            }
            stepDurations.put(PipelineStep.CACHE, System.nanoTime() - cacheStepStart);
            events.publishDecisionContextCached(new DecisionContextCachedEvent(
                    context.getMetadata().getContextId(), studentId, sessionId, cacheKey, cacheHit, LocalDateTime.now()));

            long auditStart = System.nanoTime();
            audit.record(context, validationReport, policyResult, ruleReport);
            stepDurations.put(PipelineStep.AUDIT, System.nanoTime() - auditStart);

            ContextVersion version = versionService.versionOf(context);

            long snapshotStart = System.nanoTime();
            DecisionContextSnapshot snapshot = snapshotService.createSnapshot(context, version);
            long snapshotNanos = System.nanoTime() - snapshotStart;
            stepDurations.put(PipelineStep.SNAPSHOT, snapshotNanos);
            observability.recordSnapshotCreation(snapshotNanos);

            long totalNanos = System.nanoTime() - pipelineStart;
            PipelineMetrics metrics = new PipelineMetrics(Map.copyOf(stepDurations), totalNanos);

            return new PipelineResult(context, validationReport, policyResult, ruleReport, healthReport,
                    version, snapshot, cacheHit, metrics);
        } catch (RuntimeException e) {
            observability.recordFailure();
            throw e;
        }
    }
}
