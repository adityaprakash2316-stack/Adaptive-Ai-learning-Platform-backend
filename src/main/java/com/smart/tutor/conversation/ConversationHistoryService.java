package com.smart.tutor.conversation;

import com.smart.tutor.model.ConversationHistory;
import com.smart.tutor.repository.ConversationHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Conversation History Service (Chapter 10B -- Conversation Engine).
 *
 * <p>"Store Conversation History" (chapter brief's STORE section). Maps one {@link
 * ConversationResponse} onto a durable {@code ConversationHistory} row and saves it, and turns
 * raw {@code ConversationHistoryRepository} reads into a {@link ConversationStatistics}. Mirrors
 * {@code TutorHistoryService}'s shape from Chapter 10A, adapted for a per-turn (rather than
 * per-session) history table: {@link #statistics()} first collapses every conversation down to
 * its single latest-turn row via {@link
 * com.smart.tutor.repository.ConversationHistoryRepository#findLatestTurnPerConversation()}, then
 * aggregates in Java -- an average and a group-by that would otherwise need a correlated subquery
 * nested inside a further aggregate, which plain JPQL does not express cleanly.
 *
 * <p>{@link #record(String, ConversationResponse, ConversationState)} is expected to be called by
 * {@code ConversationService} after every {@code ConversationEngine#coordinate} call, not only at
 * conversation end -- distinct from {@code TutorHistoryService#record}, which Chapter 10A only
 * calls once a session reaches a terminal status.
 */
@Service
public class ConversationHistoryService {

    private final ConversationHistoryRepository repository;

    public ConversationHistoryService(ConversationHistoryRepository repository) {
        this.repository = repository;
    }

    public ConversationHistory record(String tutorSessionId, ConversationResponse response, ConversationState state) {
        ConversationHistory history = new ConversationHistory();
        history.setConversationId(response.conversationId());
        history.setTutorSessionId(tutorSessionId);
        history.setStudentId(response.studentId());
        history.setSessionId(response.sessionId());
        history.setTurnNumber(state.turnCount());
        history.setMessageType(response.messageType().name());
        history.setMessage(response.message());
        history.setConversationState(response.conversationState().name());
        history.setCurrentTutorStep(response.currentTutorStep());
        history.setExpectedStudentAction(response.expectedStudentAction());
        return repository.save(history);
    }

    public List<ConversationHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<ConversationHistory> forConversation(String conversationId) {
        return repository.findByConversationIdOrderByTurnNumberAsc(conversationId);
    }

    public List<ConversationHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }

    public ConversationStatistics statistics() {
        List<ConversationHistory> latestPerConversation = repository.findLatestTurnPerConversation();
        if (latestPerConversation.isEmpty()) {
            return ConversationStatistics.empty();
        }

        long total = latestPerConversation.size();
        double averageTurnCount = latestPerConversation.stream()
                .mapToInt(ConversationHistory::getTurnNumber)
                .average()
                .orElse(0.0);
        Map<String, Long> distribution = latestPerConversation.stream()
                .collect(Collectors.groupingBy(ConversationHistory::getConversationState, Collectors.counting()));

        return new ConversationStatistics(total, averageTurnCount, distribution);
    }
}
