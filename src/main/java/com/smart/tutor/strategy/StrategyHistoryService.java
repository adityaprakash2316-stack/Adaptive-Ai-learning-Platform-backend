package com.smart.tutor.strategy;
import com.smart.tutor.model.StrategyHistory;
import com.smart.tutor.repository.StrategyHistoryRepository;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * Strategy History Service (Chapter 9D -- Strategy Selection Engine).
 *
 * Owns persistence of {@link StrategyHistory} rows -- same
 * "deliberately dumb" shape as {@code LearningDiagnosisHistoryService}:
 * all the "when do we write one of these" logic lives in the
 * orchestrating {@link StrategySelectionService}, which is the only
 * writer. Kept as its own class so {@code StrategyController}'s {@code
 * /history/{studentId}} read path can depend on this without depending
 * on the whole evaluate-rank-assemble pipeline.
 */
@Service
public class StrategyHistoryService {
    private final StrategyHistoryRepository repository;
    public StrategyHistoryService(StrategyHistoryRepository repository) {
        this.repository = repository;
    }
    /** Writes one history row for a freshly produced StrategyResult. */
    public StrategyHistory record(StrategyResult result) {
        StrategyHistory history = new StrategyHistory();
        history.setStrategyId(result.strategyId());
        history.setDiagnosisId(result.diagnosisId());
        history.setStudentId(result.studentId());
        history.setSessionId(result.sessionId());
        history.setSelectedStrategy(result.selectedStrategy().name());
        history.setRankingScore(result.rankingScore());
        history.setSelectionReason(result.selectionReason());
        history.setHeadline(result.teacherSummary().headline());
        history.setConfidenceOverall(result.confidence().overall());
        history.setDiagnosisReliability(result.confidence().diagnosisReliability());
        history.setRankingMargin(result.confidence().rankingMargin());
        history.setSelectedAt(result.timestamp());
        return repository.save(history);
    }
    public List<StrategyHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }
    public List<StrategyHistory> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }
    public List<StrategyHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
    /** Aggregates the full Strategy History table into a {@link StrategyStatistics} snapshot
     * for {@code GET /api/v1/strategy/statistics}. Returns {@link StrategyStatistics#empty()}
     * rather than a snapshot full of nulls/NaNs when no strategy has ever been selected yet,
     * since JPA's {@code AVG(...)} over an empty table returns null, not zero. */
    public StrategyStatistics statistics() {
        long total = repository.count();
        if (total == 0) {
            return StrategyStatistics.empty();
        }
        Map<String, Long> distribution = new HashMap<>();
        for (Object[] row : repository.selectedStrategyDistributionRaw()) {
            distribution.put((String) row[0], (Long) row[1]);
        }
        return new StrategyStatistics(
                total,
                Map.copyOf(distribution),
                orZero(repository.averageConfidenceOverall()),
                orZero(repository.averageRankingScore()),
                orZero(repository.averageRankingMargin()));
    }
    private double orZero(Double v) {
        return v == null ? 0.0 : v;
    }
}
