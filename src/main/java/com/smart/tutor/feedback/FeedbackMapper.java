package com.smart.tutor.feedback;

import com.smart.tutor.feedback.dto.FeedbackDTO;
import org.springframework.stereotype.Component;

/**
 * Feedback Mapper (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>{@link FeedbackResult} -&gt; {@link FeedbackDTO}, mirroring {@code
 * InteractionMapper#toDto(InteractionResult)} from Chapter 10D and {@code
 * LessonMapper#toDto(LessonContent)} from Chapter 10C. {@code FeedbackController} is expected to
 * call {@link #toDto(FeedbackResult)} directly from the {@code /generate} handler, the same way
 * {@code InteractionController} calls {@code InteractionMapper#toDto} itself rather than having
 * {@code InteractionService} return a DTO.
 */
@Component
public class FeedbackMapper {

    public FeedbackDTO toDto(FeedbackResult result) {
        return new FeedbackDTO(
                result.feedbackId(),
                result.studentId(),
                result.sessionId(),
                result.feedbackMessage(),
                result.feedbackType().name(),
                result.reflectionSummary().headline(),
                result.reflectionSummary().highlights(),
                result.motivationMessage(),
                result.strengths(),
                result.improvementAreas(),
                result.nextRecommendation().recommendation(),
                result.nextRecommendation().priority().name(),
                result.sessionSummary(),
                result.feedbackConfidence().overall(),
                result.feedbackConfidence().isReliable(),
                result.timestamp());
    }
}
