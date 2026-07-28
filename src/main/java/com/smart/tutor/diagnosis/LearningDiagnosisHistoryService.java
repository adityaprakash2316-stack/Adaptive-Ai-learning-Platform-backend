package com.smart.tutor.diagnosis;

import com.smart.tutor.model.LearningDiagnosisHistory;
import com.smart.tutor.repository.LearningDiagnosisHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Learning Diagnosis History Service (Chapter 9C -- Learning Diagnosis Engine).
 *
 * Owns persistence of {@link LearningDiagnosisHistory} rows -- same
 * "deliberately dumb" shape as {@code ReasoningHistoryService}: all the
 * "when do we write one of these" logic lives in the orchestrating
 * {@link LearningDiagnosisService}, which is the only writer. Kept as
 * its own class so {@code LearningDiagnosisController}'s
 * {@code /history/{studentId}} read path can depend on this without
 * depending on the whole extract-analyze-assemble pipeline.
 */
@Service
public class LearningDiagnosisHistoryService {

    private final LearningDiagnosisHistoryRepository repository;

    public LearningDiagnosisHistoryService(LearningDiagnosisHistoryRepository repository) {
        this.repository = repository;
    }

    /** Writes one history row for a freshly produced LearningDiagnosisResult. */
    public LearningDiagnosisHistory record(LearningDiagnosisResult result) {
        LearningDiagnosisHistory history = new LearningDiagnosisHistory();
        history.setDiagnosisId(result.diagnosisId());
        history.setReasoningId(result.reasoningId());
        history.setStudentId(result.studentId());
        history.setSessionId(result.sessionId());
        history.setHeadline(result.teacherSummary().headline());
        history.setLearningStyle(result.learningStyle().name());
        history.setLearningFoundation(result.learningFoundation().name());
        history.setKnowledgeReadiness(result.knowledgeReadiness().name());
        history.setRetentionStatus(result.retentionStatus().name());
        history.setReasoningAbility(result.reasoningAbility().name());
        history.setLearningStability(result.learningStability().name());
        history.setLearningMomentum(result.learningMomentum().name());
        history.setMotivation(result.motivation().name());
        history.setCognitiveLoad(result.cognitiveLoad().name());
        history.setConfidenceOverall(result.confidence().overall());
        history.setSourceReliability(result.confidence().sourceReliability());
        history.setClassificationConsistency(result.confidence().classificationConsistency());
        history.setDiagnosedAt(result.timestamp());
        return repository.save(history);
    }

    public List<LearningDiagnosisHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<LearningDiagnosisHistory> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }

    public List<LearningDiagnosisHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }

    /** Aggregates the full Learning Diagnosis History table into a {@link
     * LearningDiagnosisStatistics} snapshot for {@code GET /api/v1/diagnosis/statistics}.
     * Returns {@link LearningDiagnosisStatistics#empty()} rather than a snapshot full of
     * nulls/NaNs when no diagnosis has ever been stored yet, since JPA's {@code AVG(...)}
     * over an empty table returns null, not zero. */
    public LearningDiagnosisStatistics statistics() {
        long total = repository.count();
        if (total == 0) {
            return LearningDiagnosisStatistics.empty();
        }

        Map<String, Long> styleDistribution = new HashMap<>();
        for (Object[] row : repository.learningStyleDistributionRaw()) {
            styleDistribution.put((String) row[0], (Long) row[1]);
        }

        Map<String, Long> foundationDistribution = new HashMap<>();
        for (Object[] row : repository.learningFoundationDistributionRaw()) {
            foundationDistribution.put((String) row[0], (Long) row[1]);
        }

        return new LearningDiagnosisStatistics(
                total,
                Map.copyOf(styleDistribution),
                Map.copyOf(foundationDistribution),
                orZero(repository.averageConfidenceOverall()),
                orZero(repository.averageSourceReliability()),
                orZero(repository.averageClassificationConsistency()));
    }

    private double orZero(Double v) {
        return v == null ? 0.0 : v;
    }
}
