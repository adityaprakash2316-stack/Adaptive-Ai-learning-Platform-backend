package com.smart.tutor.reasoning;

import com.smart.tutor.model.ReasoningHistory;
import com.smart.tutor.repository.ReasoningHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reasoning History Service (Chapter 9B -- AI Reasoning Engine, Half 2).
 *
 * Owns persistence of {@link ReasoningHistory} rows -- same "deliberately
 * dumb" shape as {@code DecisionContextAudit}: all the "when do we write
 * one of these" logic lives in the orchestrating {@link ReasoningService},
 * which is the only writer. Kept as its own class so
 * {@code ReasoningController}'s {@code /history/{studentId}} read path
 * can depend on this without depending on the whole
 * extract-analyze-assemble pipeline.
 */
@Service
public class ReasoningHistoryService {

    private final ReasoningHistoryRepository repository;

    public ReasoningHistoryService(ReasoningHistoryRepository repository) {
        this.repository = repository;
    }

    /** Writes one history row for a freshly produced ReasoningResult. */
    public ReasoningHistory record(ReasoningResult result) {
        ReasoningHistory history = new ReasoningHistory();
        history.setReasoningId(result.reasoningId());
        history.setContextId(result.contextId());
        history.setStudentId(result.studentId());
        history.setSessionId(result.sessionId());
        history.setHeadline(result.summary().headline());
        history.setCurrentLearningState(result.currentLearningState().name());
        history.setLearningStability(result.learningStability());
        history.setKnowledgeReadiness(result.knowledgeReadiness());
        history.setCognitiveReadiness(result.cognitiveReadiness());
        history.setMemoryStatus(result.memoryStatus().name());
        history.setConfidenceOverall(result.confidence().overall());
        history.setReasonedAt(result.timestamp());
        return repository.save(history);
    }

    public List<ReasoningHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<ReasoningHistory> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }

    public List<ReasoningHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }

    /** Aggregates the full Reasoning History table into a {@link ReasoningStatistics}
     * snapshot for {@code GET /api/v1/reasoning/statistics}. Returns {@link
     * ReasoningStatistics#empty()} rather than a snapshot full of nulls/NaNs when no
     * reasoning result has ever been stored yet, since JPA's {@code AVG(...)} over an
     * empty table returns null, not zero. */
    public ReasoningStatistics statistics() {
        long total = repository.count();
        if (total == 0) {
            return ReasoningStatistics.empty();
        }

        Map<String, Long> distribution = new HashMap<>();
        for (Object[] row : repository.learningStateDistributionRaw()) {
            distribution.put((String) row[0], (Long) row[1]);
        }

        return new ReasoningStatistics(
                total,
                Map.copyOf(distribution),
                orZero(repository.averageLearningStability()),
                orZero(repository.averageKnowledgeReadiness()),
                orZero(repository.averageCognitiveReadiness()),
                orZero(repository.averageConfidenceOverall()));
    }

    private double orZero(Double v) {
        return v == null ? 0.0 : v;
    }
}
