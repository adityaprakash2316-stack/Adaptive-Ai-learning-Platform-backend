package com.smart.tutor.reflection;

import com.smart.tutor.model.ReflectionAudit;
import com.smart.tutor.repository.ReflectionAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class ReflectionAuditService {

    private final ReflectionAuditRepository repository;

    public ReflectionAuditService(ReflectionAuditRepository repository) {
        this.repository = repository;
    }

    public ReflectionAudit record(String reflectionId, ReflectionContext context, ReflectionResult result) {
        Objects.requireNonNull(reflectionId, "reflectionId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(result, "result");

        ReflectionAudit audit = new ReflectionAudit();
        audit.setReflectionId(reflectionId);
        audit.setStudentId(context.studentId());
        audit.setTutorSessionCount(context.tutorSessions().size());
        audit.setInteractionCount(context.interactions().size());
        audit.setFeedbackCount(context.feedbackEntries().size());
        audit.setAdaptationCount(context.adaptations().size());
        audit.setInsightCount(result.insights().size());
        audit.setRecommendationId(context.recommendationResult().recommendationId());
        audit.setDifficultyId(context.difficultyProfile().difficultyId());
        audit.setLearningPathId(context.learningPathResult().learningPathId());
        audit.setKnowledgeGapId(context.knowledgeGapReport().gapId());
        return repository.save(audit);
    }

    public List<ReflectionAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<ReflectionAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
