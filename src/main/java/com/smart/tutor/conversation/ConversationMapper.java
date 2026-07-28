package com.smart.tutor.conversation;

import com.smart.tutor.conversation.dto.ConversationDTO;
import org.springframework.stereotype.Component;

/**
 * Conversation Mapper (Chapter 10B -- Conversation Engine).
 *
 * <p>{@link ConversationResponse} -> {@link ConversationDTO}, mirroring {@code
 * TutorMapper#toDto(TutorResult)} from Chapter 10A. {@code ConversationController} (forward
 * dependency, not part of this batch) is expected to call {@link #toDto(ConversationResponse)}
 * directly from the {@code /send} and {@code /reply} handlers, the same way {@code
 * TutorController} calls {@code TutorMapper#toDto} itself rather than having {@code
 * AdaptiveTutorService} return a DTO.
 */
@Component
public class ConversationMapper {

    public ConversationDTO toDto(ConversationResponse response) {
        return new ConversationDTO(
                response.conversationId(),
                response.studentId(),
                response.sessionId(),
                response.message(),
                response.messageType().name(),
                response.conversationState().name(),
                response.currentTutorStep(),
                response.expectedStudentAction(),
                response.timestamp());
    }
}
