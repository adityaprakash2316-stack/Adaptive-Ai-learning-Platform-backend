package com.smart.tutor.reflection;

import com.smart.tutor.model.ReflectionHistory;
import com.smart.tutor.repository.ReflectionHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class ReflectionHistoryService {

    private final ReflectionHistoryRepository repository;

    public ReflectionHistoryService(ReflectionHistoryRepository repository) {
        this.repository = repository;
    }

    public ReflectionHistory record(ReflectionReport report) {
        Objects.requireNonNull(report, "report");

        ReflectionHistory history = new ReflectionHistory();
        history.setReflectionId(report.reflectionId());
        history.setStudentId(report.studentId());
        history.setReflectionScoreValue(report.reflectionScore().value());
        history.setReflectionScoreBand(report.reflectionScore().band().name());
        history.setDecisionQualityValue(report.decisionQuality().value());
        history.setRecommendationEffectivenessValue(report.recommendationEffectiveness().value());
        history.setDifficultyEffectivenessValue(report.difficultyEffectiveness().value());
        history.setLearningPathEffectivenessValue(report.learningPathEffectiveness().value());
        history.setGoalAchievementValue(report.goalAchievement().value());
        history.setLearningEffectivenessValue(report.learningEffectiveness().value());
        history.setConfidenceValue(report.reflectionConfidence().value());
        history.setConfidenceBand(report.reflectionConfidence().band().name());
        history.setStrengthCount(report.strengths().size());
        history.setWeaknessCount(report.weaknesses().size());
        history.setImprovementOpportunityCount(report.improvementOpportunities().size());
        history.setHeadline(report.reflectionSummary().headline());
        history.setHighlights(report.reflectionSummary().highlights());
        history.setGeneratedAt(report.timestamp());
        return repository.save(history);
    }

    public List<ReflectionHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<ReflectionHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
