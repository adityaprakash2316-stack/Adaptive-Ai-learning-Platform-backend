package com.smart.tutor.educationalintelligence.repository;

import com.smart.tutor.educationalintelligence.entity.EducationalIntelligenceHistory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class EducationalIntelligenceHistoryRepositoryTest {

    @Autowired
    private EducationalIntelligenceHistoryRepository repository;

    private EducationalIntelligenceHistory history(String profileId, Long studentId, double scoreValue,
                                                     String band, String readiness) {
        EducationalIntelligenceHistory history = new EducationalIntelligenceHistory();
        history.setProfileId(profileId);
        history.setStudentId(studentId);
        history.setEducationalScoreValue(scoreValue);
        history.setEducationalScoreBand(band);
        history.setLearningReadiness(readiness);
        history.setAnalyticsId("analytics-" + studentId);
        history.setPersonalizationId("personalization-" + studentId);
        history.setKnowledgeGapId("gap-" + studentId);
        history.setRecommendationId("recommendation-" + studentId);
        history.setDifficultyId("difficulty-" + studentId);
        history.setLearningPathId("learningpath-" + studentId);
        history.setReflectionId("reflection-" + studentId);
        history.setConfidenceCompletenessRatio(0.8);
        history.setHeadline("headline");
        history.setHighlights(List.of("highlight-1", "highlight-2"));
        history.setGeneratedAt(LocalDateTime.now());
        return history;
    }

    @Test
    void savePersistsAndAssignsGeneratedId() {
        EducationalIntelligenceHistory saved = repository.save(
                history("profile-1", 10L, 0.7, "HIGH", "READY"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getHighlights()).containsExactly("highlight-1", "highlight-2");
    }

    @Test
    void findByStudentIdOrderByCreatedAtDescReturnsOnlyMatchingRows() {
        repository.save(history("profile-1", 10L, 0.7, "HIGH", "READY"));
        repository.save(history("profile-2", 99L, 0.3, "LOW", "NOT_READY"));

        List<EducationalIntelligenceHistory> results = repository.findByStudentIdOrderByCreatedAtDesc(10L);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getProfileId()).isEqualTo("profile-1");
    }

    @Test
    void existsByStudentIdReflectsWhetherAnyHistoryExists() {
        assertThat(repository.existsByStudentId(10L)).isFalse();

        repository.save(history("profile-1", 10L, 0.7, "HIGH", "READY"));

        assertThat(repository.existsByStudentId(10L)).isTrue();
    }

    @Test
    void averageAndDistributionQueriesAggregateAcrossAllStudents() {
        repository.save(history("profile-1", 10L, 0.8, "HIGH", "READY"));
        repository.save(history("profile-2", 11L, 0.2, "LOW", "NOT_READY"));

        assertThat(repository.averageEducationalScoreValue()).isEqualTo(0.5);
        assertThat(repository.educationalScoreBandDistributionRaw()).hasSize(2);
        assertThat(repository.learningReadinessDistributionRaw()).hasSize(2);
    }
}
