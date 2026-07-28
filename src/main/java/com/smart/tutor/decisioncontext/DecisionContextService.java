package com.smart.tutor.decisioncontext;

import com.smart.tutor.decisioncontext.dto.DecisionContextDTO;
import com.smart.tutor.decisioncontext.dto.ValidatedDecisionContextResponse;
import com.smart.tutor.decisioncontext.policy.PolicyEvaluationResult;
import com.smart.tutor.decisioncontext.rule.DecisionRuleEngine;
import com.smart.tutor.decisioncontext.rule.RuleEvaluationReport;
import com.smart.tutor.event.DecisionContextCachedEvent;
import com.smart.tutor.event.DecisionContextCreatedEvent;
import com.smart.tutor.event.DecisionContextEventPublisher;
import com.smart.tutor.event.DecisionContextValidatedEvent;
import com.smart.tutor.event.DecisionPolicyEvaluatedEvent;
import com.smart.tutor.event.DecisionRuleEvaluatedEvent;
import com.smart.tutor.prediction.PredictionResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Decision Context Service (Chapter 9A).
 *
 * Not explicitly named in the chapter brief, but needed to tie
 * Builder -&gt; Assembler -&gt; Validator -&gt; RuleEngine -&gt; Cache -&gt; Audit -&gt;
 * Metrics together into the one callable pipeline
 * {@code DecisionContextController} uses. Every step it orchestrates
 * already exists as its own independently-testable class; this class
 * adds no new decision logic of its own -- it only sequences existing
 * steps and reports on what happened via events/audit/metrics.
 *
 * On a cache hit, Builder/Assembler/Factory are skipped entirely (per
 * {@link DecisionContextCache}'s javadoc), but Validator and
 * RuleEngine still run fresh against the cached DecisionContext --
 * both are cheap, pure, side-effect-free reads of an immutable object,
 * so re-running them costs far less than a stale validation report
 * would, and keeps "cache the expensive gather step" distinct from
 * "cache the validation outcome" (which this chapter does not do).
 */
@Service
public class DecisionContextService {

    private final DecisionContextBuilder builder;
    private final DecisionContextAssembler assembler;
    private final DecisionValidator validator;
    private final DecisionRuleEngine ruleEngine;
    private final DecisionContextCache cache;
    private final DecisionContextAudit audit;
    private final DecisionContextMetrics metrics;
    private final DecisionContextMapper mapper;
    private final DecisionContextEventPublisher events;

    /** Last successfully built-or-served DecisionContext per student, so
     * GET /api/v1/decision/context/{studentId} and the /validate
     * endpoint's "re-validate without rebuilding" path have something
     * to read without needing a fresh PredictionResponse on hand.
     * Deliberately in-memory and student-scoped only (not persisted,
     * not a second cache) -- DecisionContextCache remains the one
     * source of truth for "is this exact context still fresh"; this
     * map only remembers "what was the most recent one." */
    private final Map<Long, DecisionContext> latestByStudent = new ConcurrentHashMap<>();

    public DecisionContextService(DecisionContextBuilder builder, DecisionContextAssembler assembler,
                                   DecisionValidator validator, DecisionRuleEngine ruleEngine,
                                   DecisionContextCache cache, DecisionContextAudit audit,
                                   DecisionContextMetrics metrics, DecisionContextMapper mapper,
                                   DecisionContextEventPublisher events) {
        this.builder = builder;
        this.assembler = assembler;
        this.validator = validator;
        this.ruleEngine = ruleEngine;
        this.cache = cache;
        this.audit = audit;
        this.metrics = metrics;
        this.mapper = mapper;
        this.events = events;
    }

    /** Full pipeline: cache check -&gt; (gather -&gt; assemble on a miss) -&gt; validate -&gt;
     * evaluate rules -&gt; write audit row -&gt; record metrics -&gt; cache -&gt; return. */
    public ValidatedDecisionContextResponse buildAndValidate(Long studentId, Long sessionId, PredictionResponse prediction) {
        String predictionRequestId = prediction == null ? null : prediction.getRequestId();
        String cacheKey = cache.buildKey(studentId, sessionId, predictionRequestId);

        DecisionContext cached = cache.get(cacheKey);
        boolean cacheHit = cached != null;
        DecisionContext context;

        if (cacheHit) {
            context = cached;
        } else {
            long buildStart = System.nanoTime();
            RawMaterials raw = builder.gather(studentId, sessionId, prediction);
            context = assembler.assemble(raw);
            long buildTimeNanos = System.nanoTime() - buildStart;

            metrics.recordBuild(buildTimeNanos);
            events.publishDecisionContextCreated(new DecisionContextCreatedEvent(
                    context.getMetadata().getContextId(), studentId, sessionId, context.getCurrentTimestamp()));

            cache.put(cacheKey, context);
        }

        events.publishDecisionContextCached(new DecisionContextCachedEvent(
                context.getMetadata().getContextId(), studentId, sessionId, cacheKey, cacheHit, LocalDateTime.now()));

        latestByStudent.put(studentId, context);

        return validateAndReport(context, cacheHit, sessionId);
    }

    /** Re-validates the most recently built-or-served context for a student without
     * rebuilding it -- the chapter brief's "/validate ... without rebuilding if
     * cached" endpoint behavior. Empty if no context has been built for this
     * student yet in this process. */
    public Optional<ValidatedDecisionContextResponse> revalidateLatest(Long studentId) {
        DecisionContext context = latestByStudent.get(studentId);
        if (context == null) {
            return Optional.empty();
        }
        return Optional.of(validateAndReport(context, true, context.getSession() == null ? null : context.getSession().sessionId()));
    }

    public Optional<ValidatedDecisionContextResponse> latestForStudent(Long studentId) {
        return revalidateLatest(studentId);
    }

    /** Chapter 9A production hardening addition: exposes the raw, most-recently built-or-served
     * DecisionContext itself (not the flattened DTO {@link #latestForStudent} returns) for
     * collaborators that need the full object graph -- e.g. {@code ContextHealthService}, which
     * reads fields (KnowledgeGraphSummary, MemoryContext presence, etc.) that never made it into
     * {@code DecisionContextDTO}. Purely additive: reads the same {@code latestByStudent} map
     * every other method here already relies on, adds no new state and changes no existing
     * method's behavior. */
    public Optional<DecisionContext> latestContextForStudent(Long studentId) {
        return Optional.ofNullable(latestByStudent.get(studentId));
    }

    private ValidatedDecisionContextResponse validateAndReport(DecisionContext context, boolean cacheHit, Long sessionId) {
        Long studentId = context.getStudentId();
        String contextId = context.getMetadata().getContextId();

        long validationStart = System.nanoTime();
        ValidationReport validationReport = validator.validate(context);
        long validationTimeNanos = System.nanoTime() - validationStart;
        metrics.recordValidation(validationTimeNanos, validationReport.findings().size());
        events.publishDecisionContextValidated(new DecisionContextValidatedEvent(
                contextId, studentId, sessionId, validationReport.valid(), validationReport.findings().size(),
                LocalDateTime.now()));

        PolicyEvaluationResult policyResult = validator.evaluatePolicies(context);
        events.publishDecisionPolicyEvaluated(new DecisionPolicyEvaluatedEvent(
                contextId, studentId, sessionId, policyResult.satisfiedPolicies().size(),
                policyResult.violations().size(), LocalDateTime.now()));

        RuleEvaluationReport ruleReport = ruleEngine.evaluate(context);
        metrics.recordRuleEvaluation(ruleReport);
        metrics.recordPredictionConfidence(context.getPredictionConfidence());
        events.publishDecisionRuleEvaluated(new DecisionRuleEvaluatedEvent(
                contextId, studentId, sessionId, ruleReport.satisfiedCount(), ruleReport.failedCount(),
                LocalDateTime.now()));

        audit.record(context, validationReport, policyResult, ruleReport);

        DecisionContextDTO dto = mapper.toDto(context, cacheHit);
        return new ValidatedDecisionContextResponse(dto, ruleReport.satisfiedRuleNames(), ruleReport.failedRuleNames(),
                policyResult, validationReport, context.getMetadata());
    }
}
