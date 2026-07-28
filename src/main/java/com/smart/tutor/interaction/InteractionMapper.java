package com.smart.tutor.interaction;

import com.smart.tutor.interaction.dto.InteractionDTO;
import org.springframework.stereotype.Component;

/**
 * Interaction Mapper (Chapter 10D -- Student Interaction Engine).
 *
 * <p>{@link InteractionResult} -&gt; {@link InteractionDTO}, mirroring {@code
 * ConversationMapper#toDto(ConversationResponse)} from Chapter 10B and {@code
 * LessonMapper#toDto(LessonContent)} from Chapter 10C. {@code InteractionController} is expected
 * to call {@link #toDto(InteractionResult)} directly from the {@code /respond} and {@code
 * /evaluate} handlers, the same way {@code LessonController} calls {@code LessonMapper#toDto}
 * itself rather than having {@code LessonDeliveryService} return a DTO.
 */
@Component
public class InteractionMapper {

    public InteractionDTO toDto(InteractionResult result) {
        return new InteractionDTO(
                result.interactionId(),
                result.studentId(),
                result.sessionId(),
                result.interactionScore().value(),
                result.interactionScore().band().name(),
                result.accuracy().value(),
                result.confidence().value(),
                result.confidence().level().name(),
                result.engagement().value(),
                result.participation().value(),
                result.completionScore().value(),
                result.correctness().name(),
                result.currentStep(),
                result.currentLesson() == null ? null : result.currentLesson().name(),
                result.summary().headline(),
                result.summary().keyObservation(),
                result.timestamp());
    }
}
