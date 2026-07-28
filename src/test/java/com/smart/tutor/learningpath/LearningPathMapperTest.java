package com.smart.tutor.learningpath;

import com.smart.tutor.learningpath.dto.LearningPathDTO;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LearningPathMapperTest {

    private final LearningPathMapper mapper = new LearningPathMapper();

    @Test
    void toDtoCopiesAllFieldsFromResult() {
        LearningGoal goal = LearningGoal.of("goal-1", 1L, LearningGoalType.SHORT_TERM, "Close Gaps", "description",
                List.of("Loops"), LearningGoalPriority.HIGH, LearningGoalStatus.NOT_STARTED,
                LocalDate.now().plusDays(7));
        LearningRoadmap roadmap = LearningRoadmap.of("roadmap-1", 1L, List.of(), RoadmapSummary.of("headline",
                List.of()));
        LearningMilestone milestone = LearningMilestone.of("milestone-1", "goal-1", "Milestone", List.of("Loops"),
                LocalDate.now().plusDays(7), LearningGoalStatus.NOT_STARTED);
        LearningGoalProgress progress = LearningGoalProgress.of("goal-1", 100.0, 50.0,
                LearningGoalStatus.IN_PROGRESS);
        LearningPathSummary summary = LearningPathSummary.of("path headline", List.of("highlight-1"));
        LearningPathResult result = LearningPathResult.of("learning-path-1", 1L, List.of(goal), roadmap,
                List.of(milestone), List.of(progress), List.of("goal-1"), LocalDate.now().plusDays(7), summary);

        LearningPathDTO dto = mapper.toDto(result);

        assertThat(dto.learningPathId()).isEqualTo(result.learningPathId());
        assertThat(dto.studentId()).isEqualTo(result.studentId());
        assertThat(dto.learningGoals()).isEqualTo(result.learningGoals());
        assertThat(dto.learningRoadmap()).isEqualTo(result.learningRoadmap());
        assertThat(dto.milestones()).isEqualTo(result.milestones());
        assertThat(dto.progressTargets()).isEqualTo(result.progressTargets());
        assertThat(dto.priorityOrder()).isEqualTo(result.priorityOrder());
        assertThat(dto.expectedCompletionTimeline()).isEqualTo(result.expectedCompletionTimeline());
        assertThat(dto.headline()).isEqualTo(result.learningSummary().headline());
        assertThat(dto.highlights()).isEqualTo(result.learningSummary().highlights());
        assertThat(dto.timestamp()).isEqualTo(result.timestamp());
    }
}
