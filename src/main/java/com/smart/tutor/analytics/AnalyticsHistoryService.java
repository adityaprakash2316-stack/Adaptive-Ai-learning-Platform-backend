package com.smart.tutor.analytics;

import com.smart.tutor.model.AnalyticsHistory;
import com.smart.tutor.repository.AnalyticsHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Analytics History Service (Chapter 11A -- Learning Analytics Engine).
 *
 * <p>Owns persistence of {@link AnalyticsHistory} rows -- same "deliberately dumb" shape as
 * {@code LearningDiagnosisHistoryService}: all the "when do we write one of these" logic lives in
 * {@code LearningAnalyticsService}, the only writer. Kept as its own class so {@code
 * AnalyticsController}'s {@code /student/{studentId}} read path can depend on this without
 * depending on the whole context-build-analyze-assemble pipeline.
 */
@Service
public class AnalyticsHistoryService {

    private final AnalyticsHistoryRepository repository;

    public AnalyticsHistoryService(AnalyticsHistoryRepository repository) {
        this.repository = repository;
    }

    public AnalyticsHistory record(LearningAnalyticsReport report) {
        AnalyticsHistory history = new AnalyticsHistory();
        history.setAnalyticsId(report.analyticsId());
        history.setStudentId(report.studentId());
        history.setHeadline(report.learningSummary().headline());
        history.setHighlights(report.learningSummary().highlights());
        history.setLearningVelocityValue(report.learningVelocity().value());
        history.setLearningVelocityBand(report.learningVelocity().band().name());
        history.setMasteryScore(report.masteryStatistics().value());
        history.setMasteryBand(report.masteryStatistics().band().name());
        history.setEngagementScore(report.engagementStatistics().value());
        history.setEngagementBand(report.engagementStatistics().band().name());
        history.setAccuracyScore(report.accuracyStatistics().value());
        history.setAccuracyBand(report.accuracyStatistics().band().name());
        history.setInsightCount(report.insights().size());
        history.setGeneratedAt(report.timestamp());
        return repository.save(history);
    }

    public List<AnalyticsHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<AnalyticsHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
