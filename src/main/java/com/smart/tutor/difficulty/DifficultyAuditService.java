package com.smart.tutor.difficulty;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class DifficultyAuditService {

    private final DifficultyAuditRepository repository;

    public DifficultyAuditService(DifficultyAuditRepository repository) {
        this.repository = repository;
    }

    public DifficultyAudit record(String difficultyId, DifficultyContext context, DifficultyRecommendation recommendation) {
        Objects.requireNonNull(difficultyId, "difficultyId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(recommendation, "recommendation");

        DifficultyAudit audit = new DifficultyAudit();
        audit.setDifficultyId(difficultyId);
        audit.setStudentId(context.studentId());
        audit.setInteractionCount(context.interactions().size());
        audit.setFeedbackCount(context.feedbackEntries().size());
        audit.setAdaptationCount(context.adaptations().size());
        audit.setTutorSessionCount(context.tutorSessions().size());
        audit.setGapMasteryGapCount(context.gapMasteryGapCount());
        audit.setGapForgottenConceptCount(context.gapForgottenConceptCount());
        audit.setGapPrerequisiteGapCount(context.gapPrerequisiteGapCount());
        audit.setGapRevisionNeedCount(context.gapRevisionNeedCount());
        audit.setAdjustmentCount(recommendation.adjustments().size());
        return repository.save(audit);
    }

    public List<DifficultyAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<DifficultyAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
