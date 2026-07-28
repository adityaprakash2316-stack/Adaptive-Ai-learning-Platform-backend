package com.smart.tutor.learningpath;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class LearningPathAuditService {

    private final LearningPathAuditRepository repository;

    public LearningPathAuditService(LearningPathAuditRepository repository) {
        this.repository = repository;
    }

    public LearningPathAudit record(String learningPathId, LearningPathContext context,
                                     GoalRecommendation recommendation) {
        Objects.requireNonNull(learningPathId, "learningPathId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(recommendation, "recommendation");

        int stepCount = recommendation.roadmap().stages().stream()
                .flatMap(stage -> stage.paths().stream())
                .mapToInt(path -> path.steps().size())
                .sum();

        LearningPathAudit audit = new LearningPathAudit();
        audit.setLearningPathId(learningPathId);
        audit.setStudentId(context.studentId());
        audit.setAnalyticsMasteryBand(context.analyticsMasteryBand().name());
        audit.setGapSeverityBand(context.gapSeverityBand().name());
        audit.setRecommendationPriority(context.recommendationPriority().name());
        audit.setDifficultyLevel(context.difficultyRecommendedLevel().name());
        audit.setGoalCount(recommendation.goals().size());
        audit.setMilestoneCount(recommendation.milestones().size());
        audit.setStepCount(stepCount);
        return repository.save(audit);
    }

    public List<LearningPathAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<LearningPathAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
