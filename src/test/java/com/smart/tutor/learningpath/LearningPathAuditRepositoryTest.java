package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;

@DataJpaTest
@ActiveProfiles("test")
class LearningPathAuditRepositoryTest {

    @Autowired
    private LearningPathAuditRepository repository;

    private LearningPathAudit audit(String learningPathId, Long studentId) {
        LearningPathAudit audit = new LearningPathAudit();
        audit.setLearningPathId(learningPathId);
        audit.setStudentId(studentId);
        audit.setAnalyticsMasteryBand("MEDIUM");
        audit.setGapSeverityBand("MEDIUM");
        audit.setRecommendationPriority("MEDIUM");
        audit.setDifficultyLevel("MODERATE");
        audit.setGoalCount(3);
        audit.setMilestoneCount(5);
        audit.setStepCount(8);
        return audit;
    }

    @Test
    void savePersistsAndAssignsGeneratedId() {
        LearningPathAudit saved = repository.save(audit("learning-path-1", 10L));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void findByStudentIdOrderByCreatedAtDescReturnsOnlyMatchingRows() {
        repository.save(audit("learning-path-1", 10L));
        repository.save(audit("learning-path-2", 99L));

        List<LearningPathAudit> results = repository.findByStudentIdOrderByCreatedAtDesc(10L);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getLearningPathId()).isEqualTo("learning-path-1");
    }

    @Test
    void findTop50ByOrderByCreatedAtDescReturnsAllWhenFewerThan50() {
        repository.save(audit("learning-path-1", 10L));
        repository.save(audit("learning-path-2", 99L));

        assertThat(repository.findTop50ByOrderByCreatedAtDesc()).hasSize(2);
    }

    @Test
    void learningPathIdMustBeUnique() {
        repository.saveAndFlush(audit("learning-path-1", 10L));

        try {
            repository.saveAndFlush(audit("learning-path-1", 55L));
            fail("Expected a unique-constraint violation");
        } catch (RuntimeException expected) {
        }
    }
}
