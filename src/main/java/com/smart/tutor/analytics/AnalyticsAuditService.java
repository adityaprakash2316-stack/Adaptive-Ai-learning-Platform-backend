package com.smart.tutor.analytics;

import com.smart.tutor.model.AnalyticsAudit;
import com.smart.tutor.repository.AnalyticsAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class AnalyticsAuditService {

    private final AnalyticsAuditRepository repository;

    public AnalyticsAuditService(AnalyticsAuditRepository repository) {
        this.repository = repository;
    }

    public AnalyticsAudit record(String analyticsId, LearningAnalyticsContext context, LearningAnalyticsResult result) {
        Objects.requireNonNull(analyticsId, "analyticsId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(result, "result");

        AnalyticsAudit audit = new AnalyticsAudit();
        audit.setAnalyticsId(analyticsId);
        audit.setStudentId(context.studentId());
        audit.setTutorSessionCount(context.tutorSessions().size());
        audit.setInteractionCount(context.interactions().size());
        audit.setFeedbackCount(context.feedbackEntries().size());
        audit.setAdaptationCount(context.adaptations().size());
        audit.setDiagnosisCount(context.diagnoses().size());
        audit.setBehaviorCount(context.behaviorTimeline().size());
        audit.setInsightCount(result.insights().size());
        return repository.save(audit);
    }

    public List<AnalyticsAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<AnalyticsAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
