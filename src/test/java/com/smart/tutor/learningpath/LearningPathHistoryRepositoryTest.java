package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@DataJpaTest
@ActiveProfiles("test")
class LearningPathHistoryRepositoryTest {

    @Autowired
    private LearningPathHistoryRepository repository;

    private LearningPathHistory history(String learningPathId, Long studentId, String primaryGoalType,
                                         int goalCount, int milestoneCount) {
        LearningPathHistory history = new LearningPathHistory();
        history.setLearningPathId(learningPathId);
        history.setStudentId(studentId);
        history.setPrimaryGoalType(primaryGoalType);
        history.setGoalCount(goalCount);
        history.setMilestoneCount(milestoneCount);
        history.setPriorityOrder(List.of("goal-1"));
        history.setExpectedCompletionTimeline(LocalDate.now().plusDays(7));
        history.setHeadline("headline");
        history.setHighlights(List.of("highlight-1"));
        history.setGeneratedAt(LocalDateTime.now());
        return history;
    }

    @Test
    void savePersistsAndAssignsGeneratedId() {
        LearningPathHistory saved = repository.save(history("learning-path-1", 10L, "SHORT_TERM", 2, 3));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void findByStudentIdOrderByCreatedAtDescReturnsOnlyMatchingRows() {
        repository.save(history("learning-path-1", 10L, "SHORT_TERM", 2, 3));
        repository.save(history("learning-path-2", 99L, "WEEKLY", 4, 6));

        List<LearningPathHistory> results = repository.findByStudentIdOrderByCreatedAtDesc(10L);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getLearningPathId()).isEqualTo("learning-path-1");
    }

    @Test
    void findTop50ByOrderByCreatedAtDescReturnsAllWhenFewerThan50() {
        repository.save(history("learning-path-1", 10L, "SHORT_TERM", 2, 3));
        repository.save(history("learning-path-2", 99L, "WEEKLY", 4, 6));

        assertThat(repository.findTop50ByOrderByCreatedAtDesc()).hasSize(2);
    }

    @Test
    void averageGoalCountAndMilestoneCountComputeAcrossRows() {
        repository.save(history("learning-path-1", 10L, "SHORT_TERM", 2, 4));
        repository.save(history("learning-path-2", 99L, "WEEKLY", 4, 6));

        assertThat(repository.averageGoalCount()).isCloseTo(3.0, within(0.001));
        assertThat(repository.averageMilestoneCount()).isCloseTo(5.0, within(0.001));
    }

    @Test
    void primaryGoalTypeDistributionRawGroupsByType() {
        repository.save(history("learning-path-1", 10L, "SHORT_TERM", 2, 4));
        repository.save(history("learning-path-2", 99L, "SHORT_TERM", 3, 5));
        repository.save(history("learning-path-3", 77L, "WEEKLY", 4, 6));

        List<Object[]> distribution = repository.primaryGoalTypeDistributionRaw();

        assertThat(distribution).hasSize(2);
    }
}
