package com.smart.tutor.adaptive;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Tutor Lifecycle Manager (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>"Controls session lifecycle" (chapter brief's RESPONSIBILITIES section). Where {@link
 * TutorLifecycle} answers the pure question "is {@code from -> to} legal", this class is the
 * stateful applier: given a {@code TutorSession} and a requested {@link Action}, it works out the
 * target {@link TutorStatus}, validates the hop through {@link
 * TutorLifecycle#requireTransition(TutorStatus, TutorStatus)}, advances {@link
 * TutorState#currentStepIndex()} where the action implies movement, and returns the new {@link
 * TutorState} for {@code AdaptiveTutorEngine} to attach to the session via {@code
 * TutorSession#withState}. This class never touches {@link TutorSession#responses()} or builds a
 * {@code TutorResponse} itself -- that stays {@code AdaptiveTutorEngine}'s job, keeping this
 * class's one responsibility strictly to state-machine arithmetic.
 *
 * <p>{@link Action#START} deliberately performs two graph hops in one call --
 * {@link TutorStatus#CREATED} {@code ->} {@link TutorStatus#INITIALIZED} {@code ->} {@link
 * TutorStatus#RUNNING} -- since the brief's four POST endpoints do not include a separate
 * "initialize" call; {@link TutorContext} is already fully loaded by the time {@code
 * TutorSessionManager#create} runs, so there is nothing left for a session to do while merely
 * {@code INITIALIZED} in this chapter's own flow. The state is still real and still visible
 * through {@link TutorStatus#INITIALIZED}'s own transitions, in case a future caller starts a
 * session in two explicit steps instead of one.
 *
 * <p>{@link Action#CANCEL} is included for lifecycle completeness -- every non-terminal status
 * can legally reach {@link TutorStatus#CANCELLED} per {@link TutorLifecycle}'s graph -- but the
 * brief's GENERATE APIs section names no {@code /cancel} endpoint, so nothing in this batch calls
 * {@link #apply(TutorSession, Action)} with {@link Action#CANCEL} yet. It is provided ready for
 * {@code AdaptiveTutorService} or a future controller endpoint to use.
 */
@Component
public class TutorLifecycleManager {

    /**
     * Computes the {@link TutorState} that results from applying {@code action} to {@code
     * session}, without attaching it -- {@code AdaptiveTutorEngine} is responsible for calling
     * {@code TutorSession#withState(TutorState, TutorResponse)} itself, once it has also built the
     * {@link TutorResponse} the new state corresponds to. Keeping the two steps separate means
     * this class never needs to know how a {@link TutorResponse} is built, and {@code
     * AdaptiveTutorEngine} never needs to know how a transition is validated.
     */
    public TutorState apply(TutorSession session, Action action) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(action, "action");

        TutorStatus current = session.state().status();
        return switch (action) {
            case START -> applyStart(session, current);
            case PAUSE -> applyPause(session, current);
            case RESUME -> applyResume(session, current);
            case END -> applyEnd(session, current);
            case CANCEL -> applyCancel(session, current);
        };
    }

    private TutorState applyStart(TutorSession session, TutorStatus current) {
        TutorLifecycle.requireTransition(current, TutorStatus.INITIALIZED);
        TutorStatus running = TutorLifecycle.requireTransition(TutorStatus.INITIALIZED, TutorStatus.RUNNING);
        return stepState(session, running, 0);
    }

    private TutorState applyPause(TutorSession session, TutorStatus current) {
        TutorStatus paused = TutorLifecycle.requireTransition(current, TutorStatus.PAUSED);
        return stepState(session, paused, session.state().currentStepIndex());
    }

    private TutorState applyResume(TutorSession session, TutorStatus current) {
        TutorStatus running = TutorLifecycle.requireTransition(current, TutorStatus.RUNNING);
        return stepState(session, running, session.state().currentStepIndex());
    }

    private TutorState applyEnd(TutorSession session, TutorStatus current) {
        TutorStatus completed = TutorLifecycle.requireTransition(current, TutorStatus.COMPLETED);
        int totalSteps = session.context().totalSteps();
        int lastIndex = Math.max(totalSteps - 1, 0);
        TutorContext.StepSnapshot lastStep = session.context().stepAt(lastIndex);
        String objective = lastStep == null ? null : lastStep.objective();
        return new TutorState(completed, lastIndex, totalSteps, 100.0, objective, LocalDateTime.now());
    }

    private TutorState applyCancel(TutorSession session, TutorStatus current) {
        TutorStatus cancelled = TutorLifecycle.requireTransition(current, TutorStatus.CANCELLED);
        return stepState(session, cancelled, session.state().currentStepIndex());
    }

    private TutorState stepState(TutorSession session, TutorStatus status, int stepIndex) {
        int totalSteps = session.context().totalSteps();
        TutorContext.StepSnapshot step = session.context().stepAt(stepIndex);
        double completionPercentage = totalSteps == 0 ? 0.0 : (100.0 * stepIndex) / totalSteps;
        String objective = step == null ? null : step.objective();
        return new TutorState(status, stepIndex, totalSteps, completionPercentage, objective, LocalDateTime.now());
    }

    /** The lifecycle-affecting actions this chapter supports -- one per brief POST endpoint, plus
     * {@link #CANCEL} (see class javadoc). Nested here rather than as a top-level file, mirroring
     * {@code ExecutionStep.Priority}'s own nested-enum convention for an enum that exists only to
     * parameterize one class's behavior. */
    public enum Action {
        START,
        PAUSE,
        RESUME,
        END,
        CANCEL
    }
}
