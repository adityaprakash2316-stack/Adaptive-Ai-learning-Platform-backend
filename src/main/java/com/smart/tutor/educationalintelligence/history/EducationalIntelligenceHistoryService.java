package com.smart.tutor.educationalintelligence.history;

import com.smart.tutor.educationalintelligence.entity.EducationalIntelligenceHistory;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSnapshot;
import com.smart.tutor.educationalintelligence.model.EducationalScore;
import com.smart.tutor.educationalintelligence.model.LearningReadiness;
import com.smart.tutor.educationalintelligence.repository.EducationalIntelligenceHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class EducationalIntelligenceHistoryService {

    private final EducationalIntelligenceHistoryRepository repository;

    public EducationalIntelligenceHistoryService(EducationalIntelligenceHistoryRepository repository) {
        this.repository = repository;
    }

    public boolean hasHistory(Long studentId) {
        return repository.existsByStudentId(studentId);
    }

    public Optional<EducationalIntelligenceSnapshot> latestForStudent(Long studentId) {
        return repository.findFirstByStudentIdOrderByCreatedAtDesc(studentId).map(this::toSnapshot);
    }

    public EducationalIntelligenceSnapshot record(EducationalIntelligenceProfile profile) {
        Objects.requireNonNull(profile, "profile");

        EducationalIntelligenceHistory history = new EducationalIntelligenceHistory();
        history.setProfileId(profile.profileId());
        history.setStudentId(profile.studentId());
        history.setEducationalScoreValue(profile.educationalScore().value());
        history.setEducationalScoreBand(profile.educationalScore().band().name());
        history.setLearningReadiness(profile.learningReadiness().name());
        history.setAnalyticsId(profile.learningAnalytics().analyticsId());
        history.setPersonalizationId(profile.personalizationProfile().profileId());
        history.setKnowledgeGapId(profile.knowledgeGapProfile().gapId());
        history.setRecommendationId(profile.metadata().sourceProfileIds().get("recommendation"));
        history.setDifficultyId(profile.difficultyProfile().difficultyId());
        history.setLearningPathId(profile.learningPath().learningPathId());
        history.setReflectionId(profile.metadata().sourceProfileIds().get("reflection"));
        history.setConfidenceCompletenessRatio(profile.metadata().confidenceCompletenessRatio());
        history.setHeadline(profile.profileSummary().headline());
        history.setHighlights(profile.profileSummary().highlights());
        history.setGeneratedAt(profile.timestamp());

        return toSnapshot(repository.save(history));
    }

    public List<EducationalIntelligenceSnapshot> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .map(this::toSnapshot)
                .toList();
    }

    public List<EducationalIntelligenceSnapshot> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc().stream()
                .map(this::toSnapshot)
                .toList();
    }

    private EducationalIntelligenceSnapshot toSnapshot(EducationalIntelligenceHistory history) {
        return new EducationalIntelligenceSnapshot(
                history.getProfileId(),
                history.getStudentId(),
                history.getEducationalScoreValue(),
                EducationalScore.Band.valueOf(history.getEducationalScoreBand()),
                LearningReadiness.valueOf(history.getLearningReadiness()),
                history.getAnalyticsId(),
                history.getPersonalizationId(),
                history.getKnowledgeGapId(),
                history.getRecommendationId(),
                history.getDifficultyId(),
                history.getLearningPathId(),
                history.getReflectionId(),
                history.getConfidenceCompletenessRatio(),
                history.getHeadline(),
                history.getHighlights(),
                history.getGeneratedAt());
    }
}
