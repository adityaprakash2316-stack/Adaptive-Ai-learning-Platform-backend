package com.smart.tutor.insights;

import com.smart.tutor.model.InsightHistory;
import com.smart.tutor.repository.InsightHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InsightsHistoryService {

    private final InsightHistoryRepository repository;

    public InsightsHistoryService(InsightHistoryRepository repository) {
        this.repository = repository;
    }

    public InsightHistory record(PersonalizedLearningReport report) {
        InsightHistory history = new InsightHistory();
        history.setInsightId(report.insightId());
        history.setStudentId(report.studentId());
        history.setHeadline(report.progress().headline());
        history.setMasteryScore(report.progress().mastery().value());
        history.setEngagementScore(report.progress().engagement().value());
        history.setAccuracyScore(report.progress().accuracy().value());
        history.setWeakTopicCount(report.weakTopics().size());
        history.setStrongTopicCount(report.strongTopics().size());
        history.setActionableInsightCount(report.actionableInsights().size());
        history.setWeakTopics(report.weakTopics().stream().map(TopicInsight::conceptName).toList());
        history.setGeneratedAt(report.generatedAt());
        return repository.save(history);
    }

    public List<InsightHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<InsightHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
