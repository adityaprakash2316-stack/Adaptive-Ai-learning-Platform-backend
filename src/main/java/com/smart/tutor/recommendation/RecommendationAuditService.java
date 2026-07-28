package com.smart.tutor.recommendation;

import com.smart.tutor.model.RecommendationAudit;
import com.smart.tutor.repository.RecommendationAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class RecommendationAuditService {

    private final RecommendationAuditRepository repository;

    public RecommendationAuditService(RecommendationAuditRepository repository) {
        this.repository = repository;
    }

    public RecommendationAudit record(String recommendationId, RecommendationContext context,
                                       RecommendationProfile profile) {
        Objects.requireNonNull(recommendationId, "recommendationId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(profile, "profile");

        RecommendationAudit audit = new RecommendationAudit();
        audit.setRecommendationId(recommendationId);
        audit.setStudentId(context.studentId());
        audit.setTutorSessionCount(context.tutorSessions().size());
        audit.setInteractionCount(context.interactions().size());
        audit.setFeedbackCount(context.feedbackEntries().size());
        audit.setAdaptationCount(context.adaptations().size());
        audit.setAnalyticsInsightCount(context.analyticsInsightCount());
        audit.setWeakConceptCount(context.weakConcepts().size());
        audit.setStrongConceptCount(context.strongConcepts().size());
        audit.setReasonCount(profile.reasons().size());
        return repository.save(audit);
    }

    public List<RecommendationAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<RecommendationAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
