package com.smart.tutor.learningpath;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProgressTrackerTest {

    private final ProgressTracker tracker = new ProgressTracker();

    private LearningPathContext context(List<String> strongConcepts) {
        return new LearningPathContext(1L, LearningAnalyticsScore.Band.MEDIUM, 60.0, 5.0, 70.0, 65.0, "STEADY",
                "MODERATE", 30, "ACHIEVEMENT", RecommendationResult.Priority.MEDIUM, List.of(), List.of(),
                KnowledgeGapScore.Band.MEDIUM, 50.0, List.of(), List.of(), DifficultyLevel.MODERATE, 55.0,
                strongConcepts, List.of(), 3.5, 4.0, 5, List.of());
    }

    @Test
    void trackMarksGoalCompletedWhenAllConceptsMastered() {
        LearningGoal goal = LearningGoal.of("goal-1", 1L, LearningGoalType.SHORT_TERM, "Goal", "description",
                List.of("Loops", "Arrays"), LearningGoalPriority.MEDIUM, LearningGoalStatus.NOT_STARTED,
                LocalDate.now().plusDays(7));

        List<LearningGoalProgress> progress = tracker.track(List.of(goal), context(List.of("Loops", "Arrays")));

        assertThat(progress.get(0).status()).isEqualTo(LearningGoalStatus.COMPLETED);
        assertThat(progress.get(0).currentPercentComplete()).isEqualTo(100.0);
    }

    @Test
    void trackMarksGoalNotStartedWhenNoConceptsMastered() {
        LearningGoal goal = LearningGoal.of("goal-2", 1L, LearningGoalType.SHORT_TERM, "Goal", "description",
                List.of("Loops", "Arrays"), LearningGoalPriority.MEDIUM, LearningGoalStatus.NOT_STARTED,
                LocalDate.now().plusDays(30));

        List<LearningGoalProgress> progress = tracker.track(List.of(goal), context(List.of()));

        assertThat(progress.get(0).status()).isEqualTo(LearningGoalStatus.NOT_STARTED);
        assertThat(progress.get(0).currentPercentComplete()).isEqualTo(0.0);
    }

    @Test
    void trackMarksGoalAtRiskWhenDeadlineIsCloseAndProgressIsLow() {
        LearningGoal goal = LearningGoal.of("goal-3", 1L, LearningGoalType.SHORT_TERM, "Goal", "description",
                List.of("Loops", "Arrays", "Recursion", "Pointers"), LearningGoalPriority.HIGH,
                LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(1));

        List<LearningGoalProgress> progress = tracker.track(List.of(goal), context(List.of("Loops")));

        assertThat(progress.get(0).status()).isEqualTo(LearningGoalStatus.AT_RISK);
    }

    @Test
    void trackMarksGoalInProgressWhenPartiallyComplete() {
        LearningGoal goal = LearningGoal.of("goal-4", 1L, LearningGoalType.SHORT_TERM, "Goal", "description",
                List.of("Loops", "Arrays"), LearningGoalPriority.MEDIUM, LearningGoalStatus.NOT_STARTED,
                LocalDate.now().plusDays(30));

        List<LearningGoalProgress> progress = tracker.track(List.of(goal), context(List.of("Loops")));

        assertThat(progress.get(0).status()).isEqualTo(LearningGoalStatus.IN_PROGRESS);
    }

    @Test
    void trackTreatsGoalWithNoTargetConceptsAsComplete() {
        LearningGoal goal = LearningGoal.of("goal-5", 1L, LearningGoalType.SHORT_TERM, "Goal", "description",
                List.of(), LearningGoalPriority.LOW, LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(30));

        List<LearningGoalProgress> progress = tracker.track(List.of(goal), context(List.of()));

        assertThat(progress.get(0).currentPercentComplete()).isEqualTo(100.0);
    }

    @Test
    void trackRejectsNullArguments() {
        assertThatThrownBy(() -> tracker.track(null, context(List.of()))).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> tracker.track(List.of(), null)).isInstanceOf(NullPointerException.class);
    }
}
