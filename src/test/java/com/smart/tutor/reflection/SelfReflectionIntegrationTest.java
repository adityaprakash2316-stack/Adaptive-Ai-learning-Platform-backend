package com.smart.tutor.reflection;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SelfReflectionIntegrationTest {

    @Test
    void fullPipelineProducesConsistentReflectionReportForStudent() {
        RecommendationEvaluator recommendationEvaluator = new RecommendationEvaluator();
        DifficultyEvaluator difficultyEvaluator = new DifficultyEvaluator();
        LearningPathEvaluator learningPathEvaluator = new LearningPathEvaluator();
        GoalAchievementEvaluator goalAchievementEvaluator = new GoalAchievementEvaluator();
        StudentProgressEvaluator studentProgressEvaluator = new StudentProgressEvaluator();
        LearningEffectivenessEvaluator learningEffectivenessEvaluator = new LearningEffectivenessEvaluator();

        DecisionEvaluator decisionEvaluator = new DecisionEvaluator(recommendationEvaluator, difficultyEvaluator,
                learningPathEvaluator, goalAchievementEvaluator, studentProgressEvaluator,
                learningEffectivenessEvaluator);
        SelfReflectionAnalyzer analyzer = new SelfReflectionAnalyzer(decisionEvaluator);
        SelfReflectionManager manager = new SelfReflectionManager(analyzer);
        SelfReflectionEngine engine = new SelfReflectionEngine(manager);
        ReflectionFactory factory = new ReflectionFactory();
        ReflectionMapper mapper = new ReflectionMapper();

        Long studentId = 42L;
        ReflectionContext context = ReflectionTestFixtures.context(studentId);

        SelfReflectionEngine.Outcome outcome = engine.generate(context);
        ReflectionReport report = factory.build(studentId, context, outcome);

        assertThat(report.studentId()).isEqualTo(studentId);
        assertThat(report.reflectionId()).contains(studentId.toString());
        assertThat(report.reflectionScore()).isNotNull();
        assertThat(report.reflectionConfidence()).isNotNull();
        assertThat(report.reflectionSummary().headline()).isNotBlank();
        assertThat(report.insights()).isNotEmpty();

        var dto = mapper.toDto(report);
        assertThat(dto.reflectionId()).isEqualTo(report.reflectionId());
        assertThat(dto.reflectionScoreValue()).isEqualTo(report.reflectionScore().value());
    }
}
