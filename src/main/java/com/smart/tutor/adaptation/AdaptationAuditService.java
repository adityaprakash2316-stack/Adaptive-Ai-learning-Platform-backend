package com.smart.tutor.adaptation;

import com.smart.tutor.model.AdaptationAudit;
import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.repository.AdaptationAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class AdaptationAuditService {

    private final AdaptationAuditRepository repository;

    public AdaptationAuditService(AdaptationAuditRepository repository) {
        this.repository = repository;
    }

    public AdaptationAudit record(String tutorSessionId, Long studentId, Long sessionId,
                                   List<AdaptationHistory> sessionHistory) {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(sessionHistory, "sessionHistory");

        int adaptationCount = sessionHistory.size();
        double averagePerformance = sessionHistory.stream()
                .mapToDouble(AdaptationHistory::getOverallSessionPerformance)
                .average()
                .orElse(0.0);
        int reinforcedConceptCount = sessionHistory.stream()
                .mapToInt(row -> row.getStrengths().size())
                .sum();
        int flaggedConceptCount = sessionHistory.stream()
                .mapToInt(row -> row.getImprovementAreas().size())
                .sum();
        String finalState = sessionHistory.isEmpty()
                ? AdaptationState.DEVELOPING.name()
                : sessionHistory.get(sessionHistory.size() - 1).getAdaptationState();

        AdaptationAudit audit = new AdaptationAudit();
        audit.setTutorSessionId(tutorSessionId);
        audit.setStudentId(studentId);
        audit.setSessionId(sessionId);
        audit.setAdaptationCount(adaptationCount);
        audit.setAverageSessionPerformance(averagePerformance);
        audit.setReinforcedConceptCount(reinforcedConceptCount);
        audit.setFlaggedConceptCount(flaggedConceptCount);
        audit.setFinalAdaptationState(finalState);
        return repository.save(audit);
    }

    public List<AdaptationAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<AdaptationAudit> forSession(String tutorSessionId) {
        return repository.findByTutorSessionIdOrderByCreatedAtDesc(tutorSessionId);
    }

    public List<AdaptationAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
