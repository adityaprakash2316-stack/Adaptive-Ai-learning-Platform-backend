package com.smart.tutor.execution;

import com.smart.tutor.model.ExecutionHistory;
import com.smart.tutor.repository.ExecutionHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Execution History Service (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Maps an {@link ExecutionPlan} onto a durable {@code ExecutionHistory} row and saves it, and
 * turns raw {@code ExecutionHistoryRepository} aggregates into an {@link ExecutionStatistics}.
 * Mirrors {@code PlanningHistoryService}'s shape exactly, including treating {@code null}
 * repository averages (no rows yet) as {@code 0.0} rather than {@code NaN}.
 */
@Service
public class ExecutionHistoryService {

    private final ExecutionHistoryRepository repository;

    public ExecutionHistoryService(ExecutionHistoryRepository repository) {
        this.repository = repository;
    }

    public ExecutionHistory record(ExecutionPlan plan) {
        ExecutionHistory history = new ExecutionHistory();
        history.setExecutionPlanId(plan.executionPlanId());
        history.setBlueprintId(plan.blueprintId());
        history.setStudentId(plan.studentId());
        history.setSessionId(plan.sessionId());
        history.setStepCount(plan.steps().size());
        history.setCheckpointCount(plan.checkpoints().size());
        history.setValid(plan.validation().valid());
        history.setConfidenceOverall(plan.confidence().overall());
        history.setStageCoverage(plan.confidence().stageCoverage());
        history.setEstimatedSessionDurationMinutes(plan.estimatedSessionDurationMinutes());
        history.setHeadline(plan.summary().headline());
        history.setGeneratedAt(plan.generatedAt() != null ? plan.generatedAt() : LocalDateTime.now());
        return repository.save(history);
    }

    public List<ExecutionHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<ExecutionHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }

    public ExecutionStatistics statistics() {
        long total = repository.count();
        if (total == 0) {
            return ExecutionStatistics.empty();
        }
        Double averageConfidence = repository.averageConfidenceOverall();
        Double averageStageCoverage = repository.averageStageCoverage();
        long validCount = repository.countByValid(true);
        long invalidCount = repository.countByValid(false);

        Map<String, Long> distribution = Map.of("VALID", validCount, "INVALID", invalidCount);
        return new ExecutionStatistics(
                total,
                averageConfidence == null ? 0.0 : averageConfidence,
                averageStageCoverage == null ? 0.0 : averageStageCoverage,
                distribution);
    }
}
