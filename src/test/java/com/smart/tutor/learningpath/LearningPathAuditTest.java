package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class LearningPathAuditTest {

    @Test
    void gettersAndSettersRoundTrip() {
        LearningPathAudit audit = new LearningPathAudit();
        audit.setId(1L);
        audit.setLearningPathId("learning-path-1");
        audit.setStudentId(2L);
        audit.setAnalyticsMasteryBand("MEDIUM");
        audit.setGapSeverityBand("HIGH");
        audit.setRecommendationPriority("HIGH");
        audit.setDifficultyLevel("MODERATE");
        audit.setGoalCount(3);
        audit.setMilestoneCount(5);
        audit.setStepCount(8);
        LocalDateTime createdAt = LocalDateTime.now();
        audit.setCreatedAt(createdAt);

        assertThat(audit.getId()).isEqualTo(1L);
        assertThat(audit.getLearningPathId()).isEqualTo("learning-path-1");
        assertThat(audit.getStudentId()).isEqualTo(2L);
        assertThat(audit.getAnalyticsMasteryBand()).isEqualTo("MEDIUM");
        assertThat(audit.getGapSeverityBand()).isEqualTo("HIGH");
        assertThat(audit.getRecommendationPriority()).isEqualTo("HIGH");
        assertThat(audit.getDifficultyLevel()).isEqualTo("MODERATE");
        assertThat(audit.getGoalCount()).isEqualTo(3);
        assertThat(audit.getMilestoneCount()).isEqualTo(5);
        assertThat(audit.getStepCount()).isEqualTo(8);
        assertThat(audit.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void onCreateSetsCreatedAtWhenNull() {
        LearningPathAudit audit = new LearningPathAudit();

        assertThat(audit.getCreatedAt()).isNull();

        audit.onCreate();

        assertThat(audit.getCreatedAt()).isNotNull();
    }

    @Test
    void onCreateDoesNotOverrideExistingCreatedAt() {
        LearningPathAudit audit = new LearningPathAudit();
        LocalDateTime fixed = LocalDateTime.of(2024, 1, 1, 0, 0);
        audit.setCreatedAt(fixed);

        audit.onCreate();

        assertThat(audit.getCreatedAt()).isEqualTo(fixed);
    }
}
