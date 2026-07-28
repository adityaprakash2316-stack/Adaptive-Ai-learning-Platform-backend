package com.smart.tutor.insights;

import com.smart.tutor.model.InsightAudit;
import com.smart.tutor.repository.InsightAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InsightsAuditService {

    private final InsightAuditRepository repository;

    public InsightsAuditService(InsightAuditRepository repository) {
        this.repository = repository;
    }

    public InsightAudit record(InsightsContext context, PersonalizedLearningReport report) {
        InsightAudit audit = new InsightAudit();
        audit.setInsightId(report.insightId());
        audit.setStudentId(report.studentId());
        audit.setConceptMasteryRowsRead(context.conceptMasteries().size());
        audit.setAnalyticsSnapshotsRead(context.historicalSnapshots().size());
        audit.setGoalsRead(context.learningPathResult().learningGoals().size());
        audit.setUsedAiNarrative(report.actionableInsights().stream().anyMatch(ActionableInsight::aiGenerated));
        return repository.save(audit);
    }

    public List<InsightAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<InsightAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
