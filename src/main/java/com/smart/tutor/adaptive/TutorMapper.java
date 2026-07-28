package com.smart.tutor.adaptive;

import com.smart.tutor.adaptive.dto.TutorDTO;
import org.springframework.stereotype.Component;

/**
 * Tutor Mapper (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>{@link TutorResult} -> {@link TutorDTO}, mirroring {@code ExecutionMapper#toDto}. {@code
 * TutorController} (forward dependency, next batch) will call {@link #toDto(TutorResult)}
 * directly from the {@code /start}, {@code /pause}, {@code /resume}, and {@code /end} handlers,
 * the same way {@code ExecutionController} calls {@code ExecutionMapper#toDto} itself rather than
 * having {@code ExecutionPlanService} return a DTO.
 *
 * <p>{@link #toDto(TutorSession)} is an additional overload beyond the single mapping {@code
 * ExecutionMapper} needed: {@code GET /api/v1/tutor/session/{sessionId}} must render a session's
 * current state without a fresh {@link TutorResult} having just been computed by {@link
 * AdaptiveTutorEngine}, so this overload derives an equivalent view directly from a {@link
 * TutorSession}'s own {@link TutorState} and {@link TutorSession#latestResponse()}.
 */
@Component
public class TutorMapper {

    public TutorDTO toDto(TutorResult result) {
        TutorResponse response = result.tutorResponse();
        return new TutorDTO(
                result.tutorSessionId(),
                result.studentId(),
                result.currentStep(),
                result.currentState().name(),
                response.action(),
                response.stage(),
                result.currentObjective(),
                response.description(),
                response.checkpoint(),
                response.blockingCheckpoint(),
                result.executionProgress(),
                result.completionPercentage(),
                result.timestamp());
    }

    public TutorDTO toDto(TutorSession session) {
        TutorResponse latest = session.latestResponse();
        TutorState state = session.state();
        int totalSteps = state.totalSteps();
        double executionProgress = totalSteps == 0 ? 0.0 : state.currentStepIndex() / (double) totalSteps;

        return new TutorDTO(
                session.tutorSessionId(),
                session.studentId(),
                state.currentStepIndex() + 1,
                state.status().name(),
                latest == null ? "NONE" : latest.action(),
                latest == null ? "NONE" : latest.stage(),
                state.currentObjective(),
                latest == null ? "Session not yet started." : latest.description(),
                latest != null && latest.checkpoint(),
                latest != null && latest.blockingCheckpoint(),
                executionProgress,
                state.completionPercentage(),
                latest == null ? session.updatedAt() : latest.generatedAt());
    }
}
