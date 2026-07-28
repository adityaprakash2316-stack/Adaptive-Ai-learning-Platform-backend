package com.smart.tutor.planning;

import com.smart.tutor.model.PlanningHistory;
import com.smart.tutor.repository.PlanningHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Planning History Service (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Maps a {@link PlanningBlueprint} onto a durable {@code PlanningHistory} row and saves it,
 * and turns raw {@code PlanningHistoryRepository} aggregates into a {@link PlanningStatistics}.
 * Mirrors {@code StrategyHistoryService}'s shape exactly, including treating {@code null}
 * repository averages (no rows yet) as {@code 0.0} rather than {@code NaN}.
 *
 * <p><b>Forward dependency:</b> {@code PlanningHistory} (model) and {@code
 * PlanningHistoryRepository} (repository) ship in the next batch. {@code
 * PlanningHistoryRepository} is expected to expose {@code findByStudentIdOrderByCreatedAtDesc},
 * {@code findTop50ByOrderByCreatedAtDesc}, {@code count}, {@code averageConfidenceOverall},
 * {@code averageSequenceCompleteness}, and {@code selectedStrategyDistributionRaw} -- the same
 * query shapes {@code StrategyHistoryRepository} exposes for Chapter 9D.
 */
@Service
public class PlanningHistoryService {

    private final PlanningHistoryRepository repository;

    public PlanningHistoryService(PlanningHistoryRepository repository) {
        this.repository = repository;
    }

    public PlanningHistory record(PlanningBlueprint blueprint) {
        PlanningHistory history = new PlanningHistory();
        history.setBlueprintId(blueprint.blueprintId());
        history.setStrategyId(blueprint.strategyId());
        history.setStudentId(blueprint.studentId());
        history.setSessionId(blueprint.sessionId());
        history.setSelectedStrategy(blueprint.selectedStrategy().name());
        history.setDifficultyProgression(blueprint.difficultyProgression().name());
        history.setStageCount(blueprint.teachingFlow().size());
        history.setPracticePosition(blueprint.practicePosition());
        history.setAssessmentPosition(blueprint.assessmentPosition());
        history.setRevisionPosition(blueprint.revisionPosition());
        history.setHeadline(blueprint.teacherSummary().headline());
        history.setConfidenceOverall(blueprint.confidence().overall());
        history.setSequenceCompleteness(blueprint.confidence().sequenceCompleteness());
        history.setPlannedAt(blueprint.createdAt() != null ? blueprint.createdAt() : LocalDateTime.now());
        return repository.save(history);
    }

    public List<PlanningHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<PlanningHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }

    public PlanningStatistics statistics() {
        long total = repository.count();
        if (total == 0) {
            return PlanningStatistics.empty();
        }
        Double averageConfidence = repository.averageConfidenceOverall();
        Double averageCompleteness = repository.averageSequenceCompleteness();
        List<Object[]> raw = repository.selectedStrategyDistributionRaw();

        Map<String, Long> distribution = new LinkedHashMap<>();
        for (Object[] row : raw) {
            distribution.put((String) row[0], ((Number) row[1]).longValue());
        }
        return new PlanningStatistics(
                total,
                averageConfidence == null ? 0.0 : averageConfidence,
                averageCompleteness == null ? 0.0 : averageCompleteness,
                distribution);
    }
}
