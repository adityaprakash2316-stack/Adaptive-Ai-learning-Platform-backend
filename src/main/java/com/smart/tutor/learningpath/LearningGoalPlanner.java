package com.smart.tutor.learningpath;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Component
public class LearningGoalPlanner {

    private static final int SHORT_TERM_DAYS = 7;
    private static final int WEEKLY_DAYS = 7;
    private static final int MONTHLY_DAYS = 30;
    private static final int LONG_TERM_DAYS = 90;
    private static final int MAX_CONCEPTS_PER_GOAL = 5;

    public List<LearningGoal> plan(LearningPathContext context) {
        Objects.requireNonNull(context, "context");
        List<LearningGoal> goals = new ArrayList<>();

        goals.add(buildShortTermGoal(context));
        goals.add(buildWeeklyGoal(context));
        goals.add(buildMonthlyGoal(context));
        goals.add(buildLongTermGoal(context));

        return List.copyOf(goals);
    }

    private LearningGoal buildShortTermGoal(LearningPathContext context) {
        Set<String> concepts = new LinkedHashSet<>();
        concepts.addAll(context.gapMissingConceptNames());
        concepts.addAll(context.gapWeakConceptNames());
        List<String> targetConcepts = cap(concepts);

        LearningGoalPriority priority = context.gapSeverityBand() == KnowledgeGapScore.Band.HIGH
                ? LearningGoalPriority.CRITICAL
                : context.gapSeverityBand() == KnowledgeGapScore.Band.MEDIUM
                ? LearningGoalPriority.HIGH : LearningGoalPriority.MEDIUM;

        String description = "Close immediate knowledge gaps identified for student " + context.studentId()
                + " with gap severity " + context.gapSeverityBand() + ".";

        return LearningGoal.of("goal-" + context.studentId() + "-short-" + System.currentTimeMillis(),
                context.studentId(), LearningGoalType.SHORT_TERM, "Close Immediate Knowledge Gaps", description,
                targetConcepts, priority, LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(SHORT_TERM_DAYS));
    }

    private LearningGoal buildWeeklyGoal(LearningPathContext context) {
        Set<String> concepts = new LinkedHashSet<>();
        concepts.addAll(context.recommendedTopicNames());
        concepts.addAll(context.recommendedRevisionNames());
        List<String> targetConcepts = cap(concepts);

        LearningGoalPriority priority = context.recommendationPriority() == RecommendationResult.Priority.HIGH
                ? LearningGoalPriority.HIGH : LearningGoalPriority.MEDIUM;

        String description = "Build weekly fluency across recommended topics and revision areas for student "
                + context.studentId() + ".";

        return LearningGoal.of("goal-" + context.studentId() + "-weekly-" + System.currentTimeMillis(),
                context.studentId(), LearningGoalType.WEEKLY, "Weekly Practice And Revision Goal", description,
                targetConcepts, priority, LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(WEEKLY_DAYS));
    }

    private LearningGoal buildMonthlyGoal(LearningPathContext context) {
        Set<String> concepts = new LinkedHashSet<>();
        concepts.addAll(context.weakConcepts());
        concepts.addAll(context.gapWeakConceptNames());
        List<String> targetConcepts = cap(concepts);

        LearningGoalPriority priority = switch (context.difficultyRecommendedLevel()) {
            case CHALLENGING, ADVANCED, MODERATELY_CHALLENGING -> LearningGoalPriority.HIGH;
            case MODERATE -> LearningGoalPriority.MEDIUM;
            default -> LearningGoalPriority.LOW;
        };

        String description = "Consolidate mastery over one month at difficulty level "
                + context.difficultyRecommendedLevel() + " for student " + context.studentId() + ".";

        return LearningGoal.of("goal-" + context.studentId() + "-monthly-" + System.currentTimeMillis(),
                context.studentId(), LearningGoalType.MONTHLY, "Monthly Mastery Consolidation Goal", description,
                targetConcepts, priority, LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(MONTHLY_DAYS));
    }

    private LearningGoal buildLongTermGoal(LearningPathContext context) {
        Set<String> concepts = new LinkedHashSet<>();
        concepts.addAll(context.strongConcepts());
        concepts.addAll(context.recommendedTopicNames());
        List<String> targetConcepts = cap(concepts);

        LearningGoalPriority priority = context.analyticsMasteryBand() == LearningAnalyticsScore.Band.LOW
                ? LearningGoalPriority.HIGH : LearningGoalPriority.MEDIUM;

        String description = "Achieve long-term curriculum mastery and learning velocity growth for student "
                + context.studentId() + ".";

        return LearningGoal.of("goal-" + context.studentId() + "-long-" + System.currentTimeMillis(),
                context.studentId(), LearningGoalType.LONG_TERM, "Long-Term Curriculum Mastery Goal", description,
                targetConcepts, priority, LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(LONG_TERM_DAYS));
    }

    private List<String> cap(Set<String> concepts) {
        List<String> list = new ArrayList<>(concepts);
        if (list.size() > MAX_CONCEPTS_PER_GOAL) {
            return List.copyOf(list.subList(0, MAX_CONCEPTS_PER_GOAL));
        }
        return List.copyOf(list);
    }
}
