package com.smart.tutor.knowledgegap;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class KnowledgeGapAuditService {

    private final KnowledgeGapAuditRepository repository;

    public KnowledgeGapAuditService(KnowledgeGapAuditRepository repository) {
        this.repository = repository;
    }

    public KnowledgeGapAudit record(String gapId, KnowledgeGapContext context, KnowledgeGapProfile profile) {
        Objects.requireNonNull(gapId, "gapId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(profile, "profile");

        KnowledgeGapAudit audit = new KnowledgeGapAudit();
        audit.setGapId(gapId);
        audit.setStudentId(context.studentId());
        audit.setInteractionCount(context.interactions().size());
        audit.setFeedbackCount(context.feedbackEntries().size());
        audit.setAdaptationCount(context.adaptations().size());
        audit.setTutorSessionCount(context.tutorSessions().size());
        audit.setAnalyticsInsightCount(context.analyticsInsightCount());
        audit.setWeakConceptCount(context.weakConcepts().size());
        audit.setStrongConceptCount(context.strongConcepts().size());
        audit.setDependencyFindingCount(profile.dependencyFindings().size());
        audit.setReasonCount(profile.reasons().size());
        return repository.save(audit);
    }

    public List<KnowledgeGapAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<KnowledgeGapAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
