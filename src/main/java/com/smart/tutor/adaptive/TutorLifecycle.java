package com.smart.tutor.adaptive;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Tutor Lifecycle (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>"Controls session lifecycle" is named on {@code TutorLifecycleManager} in the chapter
 * brief's CREATE PACKAGE list, but the brief's own RESPONSIBILITIES section only ever describes
 * the lifecycle in the singular, stateless sense of "is this transition allowed" -- so, mirroring
 * {@code ExecutionValidation}'s split between a pure static rule ({@link
 * #requireTransition(TutorStatus, TutorStatus)}) and a stateful applier, this class is that pure
 * rule and {@link TutorLifecycleManager} is the stateful applier that calls it. Splitting the two
 * gives {@code TutorLifecycleManagerTest} and a standalone {@code TutorLifecycleTest} distinct
 * things to verify: this class's graph in isolation, and {@link TutorLifecycleManager}'s actual
 * effect on a {@code TutorSession} in the other.
 *
 * <p>The transition graph below is intentionally permissive about {@link
 * TutorStatus#WAITING_FOR_STUDENT} and {@link TutorStatus#EVALUATING}: this chapter's own {@link
 * AdaptiveTutorEngine} never assigns either state (no conversation or evaluation is implemented
 * here, per the brief's IMPORTANT section), but the graph already accounts for both so Chapter
 * 10B's Conversation Engine can drive a session into and out of them without this file changing.
 */
public final class TutorLifecycle {

    private static final Map<TutorStatus, Set<TutorStatus>> ALLOWED_TRANSITIONS = buildGraph();

    private TutorLifecycle() {
    }

    private static Map<TutorStatus, Set<TutorStatus>> buildGraph() {
        Map<TutorStatus, Set<TutorStatus>> graph = new EnumMap<>(TutorStatus.class);
        graph.put(TutorStatus.CREATED, EnumSet.of(TutorStatus.INITIALIZED, TutorStatus.CANCELLED));
        graph.put(TutorStatus.INITIALIZED, EnumSet.of(TutorStatus.RUNNING, TutorStatus.CANCELLED));
        graph.put(TutorStatus.RUNNING, EnumSet.of(
                TutorStatus.WAITING_FOR_STUDENT, TutorStatus.EVALUATING, TutorStatus.PAUSED,
                TutorStatus.COMPLETED, TutorStatus.CANCELLED));
        graph.put(TutorStatus.WAITING_FOR_STUDENT, EnumSet.of(
                TutorStatus.RUNNING, TutorStatus.EVALUATING, TutorStatus.PAUSED, TutorStatus.CANCELLED));
        graph.put(TutorStatus.EVALUATING, EnumSet.of(
                TutorStatus.RUNNING, TutorStatus.WAITING_FOR_STUDENT, TutorStatus.PAUSED,
                TutorStatus.COMPLETED, TutorStatus.CANCELLED));
        graph.put(TutorStatus.PAUSED, EnumSet.of(TutorStatus.RUNNING, TutorStatus.CANCELLED));
        graph.put(TutorStatus.COMPLETED, EnumSet.noneOf(TutorStatus.class));
        graph.put(TutorStatus.CANCELLED, EnumSet.noneOf(TutorStatus.class));
        return graph;
    }

    /** Whether {@code from -> to} is a legal single-hop transition. Same-state ({@code from ==
     * to}) is never legal here -- callers that mean "no-op" should not call this method at all. */
    public static boolean canTransition(TutorStatus from, TutorStatus to) {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        return ALLOWED_TRANSITIONS.get(from).contains(to);
    }

    /**
     * Validates {@code from -> to} and returns {@code to} unchanged, so callers can chain this
     * inside an expression the way {@code TutorLifecycleManager} does when building a new {@code
     * TutorState}. Throws {@link IllegalStateException} -- not a checked exception, since an
     * illegal transition is a programming error inside this backend (the controller layer never
     * lets a caller pick an arbitrary target state), not a recoverable input-validation failure.
     */
    public static TutorStatus requireTransition(TutorStatus from, TutorStatus to) {
        if (!canTransition(from, to)) {
            throw new IllegalStateException("Illegal tutor session transition: " + from + " -> " + to);
        }
        return to;
    }

    /** Terminal states admit no further transition; see {@link TutorStatus#COMPLETED} and {@link
     * TutorStatus#CANCELLED}'s javadoc. */
    public static boolean isTerminal(TutorStatus status) {
        Objects.requireNonNull(status, "status");
        return ALLOWED_TRANSITIONS.get(status).isEmpty();
    }
}
