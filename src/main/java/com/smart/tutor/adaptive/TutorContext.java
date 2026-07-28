package com.smart.tutor.adaptive;

import com.smart.tutor.execution.ExecutionCheckpoint;
import com.smart.tutor.execution.ExecutionPlan;
import com.smart.tutor.execution.ExecutionStep;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Tutor Context (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>"Stores temporary session information" (chapter brief's RESPONSIBILITIES section) -- the
 * extraction boundary off {@link ExecutionPlan}, mirroring the role {@code ExecutionContext}
 * itself played in front of {@code PlanningBlueprint} in Chapter 9F. {@link
 * #from(ExecutionPlan)} copies out every field a {@code TutorSession} could need into a plain,
 * immutable snapshot with no live reference back to the source {@link ExecutionPlan} -- keeping
 * the chapter brief's "receives ONLY ExecutionPlan, never directly call Prediction Engine /
 * Reasoning Engine / Learning Diagnosis / Strategy Selection / Execution Planning / Memory /
 * Knowledge Graph" boundary a mechanical guarantee rather than a convention {@code
 * AdaptiveTutorEngine} has to remember to honor on every call.
 *
 * <p>Unlike {@code ExecutionContext} (provided in Chapter 9F as a not-yet-wired extraction point
 * for a future consumer), this type sits directly on the Chapter 10A call path: {@code
 * TutorSessionManager#create} requires a {@code TutorContext}, never an {@link ExecutionPlan}
 * directly, so every class downstream of session creation -- {@code TutorSession}, {@code
 * AdaptiveTutorEngine}, {@code TutorLifecycleManager} -- only ever depends on this type.
 *
 * <p>{@link #steps()} deliberately carries only the fields {@link TutorResponse} needs to
 * describe a step structurally ({@link StepSnapshot#action()}, {@link StepSnapshot#stage()},
 * etc.) -- never the full {@link ExecutionStep} record -- so nothing downstream can accidentally
 * reach back into {@code com.smart.tutor.execution} types.
 */
public record TutorContext(
        String executionPlanId,
        String blueprintId,
        Long studentId,
        Long sessionId,
        List<StepSnapshot> steps,
        Set<Integer> checkpointStepNumbers,
        Set<Integer> blockingCheckpointStepNumbers,
        int estimatedSessionDurationMinutes,
        LocalDateTime planGeneratedAt) {

    public TutorContext {
        Objects.requireNonNull(executionPlanId, "executionPlanId");
        Objects.requireNonNull(blueprintId, "blueprintId");
        Objects.requireNonNull(studentId, "studentId");
        steps = steps == null ? List.of() : List.copyOf(steps);
        checkpointStepNumbers = checkpointStepNumbers == null ? Set.of() : Set.copyOf(checkpointStepNumbers);
        blockingCheckpointStepNumbers = blockingCheckpointStepNumbers == null
                ? Set.of() : Set.copyOf(blockingCheckpointStepNumbers);
        if (estimatedSessionDurationMinutes < 0) {
            throw new IllegalArgumentException("estimatedSessionDurationMinutes must be >= 0");
        }
    }

    /**
     * Copies every field a {@code TutorSession} needs out of an {@link ExecutionPlan}. Intended
     * to be called exactly once, at {@code TutorSessionManager#create} -- nothing below that call
     * should ever see the {@link ExecutionPlan} itself again, the same discipline {@code
     * ExecutionContext.from(PlanningBlueprint)} documents in Chapter 9F.
     */
    public static TutorContext from(ExecutionPlan plan) {
        Objects.requireNonNull(plan, "plan");
        List<StepSnapshot> snapshots = plan.steps().stream().map(StepSnapshot::of).toList();
        Set<Integer> checkpoints = plan.checkpoints().stream()
                .map(ExecutionCheckpoint::stepNumber)
                .collect(Collectors.toUnmodifiableSet());
        Set<Integer> blocking = plan.checkpoints().stream()
                .filter(ExecutionCheckpoint::blocking)
                .map(ExecutionCheckpoint::stepNumber)
                .collect(Collectors.toUnmodifiableSet());
        return new TutorContext(
                plan.executionPlanId(),
                plan.blueprintId(),
                plan.studentId(),
                plan.sessionId(),
                snapshots,
                checkpoints,
                blocking,
                plan.estimatedSessionDurationMinutes(),
                plan.generatedAt());
    }

    public int totalSteps() {
        return steps.size();
    }

    /** Zero-based lookup matching {@link TutorState#currentStepIndex()}; returns {@code null} if
     * the session has advanced past the last step (e.g. immediately after an {@code END}). */
    public StepSnapshot stepAt(int index) {
        if (index < 0 || index >= steps.size()) {
            return null;
        }
        return steps.get(index);
    }

    /** Whether {@code stepNumber} is any {@code ExecutionCheckpoint} -- blocking or not. */
    public boolean isCheckpoint(int stepNumber) {
        return checkpointStepNumbers.contains(stepNumber);
    }

    /** Whether {@code stepNumber} is specifically a <em>blocking</em> {@code
     * ExecutionCheckpoint} -- the Adaptive Tutor should wait for a response before continuing. */
    public boolean isBlockingCheckpoint(int stepNumber) {
        return blockingCheckpointStepNumbers.contains(stepNumber);
    }

    /**
     * A structural, content-free description of one {@link ExecutionStep} -- everything {@link
     * TutorResponse} needs to report which instruction the session is now on, without ever
     * carrying the tutoring content itself (no lesson text, hint, or quiz question is generated
     * anywhere in this chapter; see the brief's IMPORTANT section).
     */
    public record StepSnapshot(
            int stepNumber,
            String action,
            String stage,
            String description,
            String objective,
            String expectedOutcome,
            int estimatedDurationMinutes) {

        public StepSnapshot {
            Objects.requireNonNull(action, "action");
            Objects.requireNonNull(stage, "stage");
            Objects.requireNonNull(description, "description");
            Objects.requireNonNull(objective, "objective");
            Objects.requireNonNull(expectedOutcome, "expectedOutcome");
        }

        static StepSnapshot of(ExecutionStep step) {
            return new StepSnapshot(
                    step.stepNumber(),
                    step.action().name(),
                    step.stage().name(),
                    step.description(),
                    step.objective(),
                    step.expectedOutcome(),
                    step.estimatedDurationMinutes());
        }
    }
}
