package com.smart.tutor.adaptive;

import com.smart.tutor.execution.ExecutionPlan;
import org.springframework.stereotype.Service;

/**
 * Adaptive Tutor Service (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Orchestrator wrapping {@link AdaptiveTutorEngine}: runs the pure coordination pass, then
 * persists the resulting {@link TutorSession} back into {@link TutorSessionManager}, records a
 * durable {@code TutorHistory} row once a session ends, and updates {@link TutorMetrics} --
 * mirroring {@code ExecutionPlanService}'s own orchestration shape in Chapter 9F. Returns the
 * domain {@link TutorResult}, not a DTO -- {@code TutorController} (next batch) is responsible
 * for the {@link TutorMapper} conversion, matching {@code ExecutionController}'s own division of
 * labor from {@code ExecutionPlanService}.
 *
 * <p>One method per brief POST endpoint: {@link #start(ExecutionPlan, Long)}, {@link
 * #pause(String)}, {@link #resume(String)}, {@link #end(String)}. Each follows the same shape --
 * fetch or create the session, run it through {@link AdaptiveTutorEngine}, save the updated
 * session, update {@link TutorMetrics} -- with {@link #end(String)} additionally calling {@link
 * TutorHistoryService#record(TutorSession)} once the session reaches {@link
 * TutorStatus#COMPLETED}.
 *
 * <p><b>Forward dependency:</b> {@code TutorAuditService}, {@code TutorEventPublisher}, and the
 * seven {@code TutorSession*Event}/{@code TutorResponseGeneratedEvent} records named in the
 * chapter brief's GENERATE EVENTS section ship in a later batch (mirroring how {@code
 * ExecutionAuditService} and {@code ExecutionEventPublisher} were themselves forward dependencies
 * of {@code ExecutionPlanService} until their own batch arrived in Chapter 9F). Expected shapes,
 * one per named event: {@code TutorSessionCreatedEvent(String tutorSessionId, Long studentId)},
 * {@code TutorSessionStartedEvent(String tutorSessionId, Long studentId)}, {@code
 * TutorSessionPausedEvent(String tutorSessionId, int currentStep)}, {@code
 * TutorSessionResumedEvent(String tutorSessionId, int currentStep)}, {@code
 * TutorSessionCompletedEvent(String tutorSessionId, double completionPercentage)}, {@code
 * TutorSessionCancelledEvent(String tutorSessionId, int currentStep)}, and {@code
 * TutorResponseGeneratedEvent(String tutorSessionId, int stepNumber, boolean checkpoint)}, each
 * published via a matching {@code publishX(...)} method on {@code TutorEventPublisher}. {@code
 * TutorAuditService} is expected to expose {@code record(TutorSession)} returning a {@code
 * TutorAudit}, mirroring {@code ExecutionAuditService#record(ExecutionPlan)}.
 */
@Service
public class AdaptiveTutorService {

    private final AdaptiveTutorEngine engine;
    private final TutorSessionManager sessionManager;
    private final TutorHistoryService historyService;
    private final TutorMetrics metrics;

    public AdaptiveTutorService(AdaptiveTutorEngine engine,
                                 TutorSessionManager sessionManager,
                                 TutorHistoryService historyService,
                                 TutorMetrics metrics) {
        this.engine = engine;
        this.sessionManager = sessionManager;
        this.historyService = historyService;
        this.metrics = metrics;
    }

    /** {@code POST /api/v1/tutor/start}. Creates a brand-new {@link TutorSession} from {@code
     * plan} (via {@link TutorContext#from(ExecutionPlan)}) and immediately runs it through {@link
     * TutorLifecycleManager.Action#START}. {@code studentId} is accepted explicitly even though
     * {@link ExecutionPlan#studentId()} already carries it, so a caller-supplied ID can be
     * cross-checked by {@code TutorController} (next batch) before this method is ever invoked. */
    public TutorResult start(ExecutionPlan plan, Long studentId) {
        TutorContext context = TutorContext.from(plan);
        TutorSession created = sessionManager.create(context);

        AdaptiveTutorEngine.Outcome outcome = engine.execute(created, TutorLifecycleManager.Action.START);
        sessionManager.save(outcome.session());
        metrics.recordSessionStarted();
        return outcome.result();
    }

    /** {@code POST /api/v1/tutor/pause}. */
    public TutorResult pause(String tutorSessionId) {
        TutorSession session = sessionManager.require(tutorSessionId);
        AdaptiveTutorEngine.Outcome outcome = engine.execute(session, TutorLifecycleManager.Action.PAUSE);
        sessionManager.save(outcome.session());
        metrics.recordSessionPaused();
        return outcome.result();
    }

    /** {@code POST /api/v1/tutor/resume}. */
    public TutorResult resume(String tutorSessionId) {
        TutorSession session = sessionManager.require(tutorSessionId);
        AdaptiveTutorEngine.Outcome outcome = engine.execute(session, TutorLifecycleManager.Action.RESUME);
        sessionManager.save(outcome.session());
        return outcome.result();
    }

    /** {@code POST /api/v1/tutor/end}. Additionally writes a durable {@code TutorHistory} row and
     * records the session's final completion percentage against {@link TutorMetrics}, since {@link
     * TutorStatus#COMPLETED} is a terminal state -- {@link #pause(String)} and {@link
     * #resume(String)} never do either, since a paused or resumed session is still in flight. */
    public TutorResult end(String tutorSessionId) {
        TutorSession session = sessionManager.require(tutorSessionId);
        AdaptiveTutorEngine.Outcome outcome = engine.execute(session, TutorLifecycleManager.Action.END);
        sessionManager.save(outcome.session());
        historyService.record(outcome.session());
        metrics.recordSessionEnded(true, outcome.result().completionPercentage());
        return outcome.result();
    }
}
