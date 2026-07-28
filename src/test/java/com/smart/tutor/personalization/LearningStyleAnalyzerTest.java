package com.smart.tutor.personalization;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningStyleAnalyzerTest {

    private final LearningStyleAnalyzer analyzer = new LearningStyleAnalyzer();

    private PersonalizationContext.InteractionSnapshot interaction(String lessonType) {
        return new PersonalizationContext.InteractionSnapshot(lessonType, "CORRECT", 0.5, 0.5, 0.5, 0.5, 0.5, 1,
                1000L, LocalDateTime.now());
    }

    private PersonalizationContext context(String favoriteExampleType, String profileLearningStyle,
                                            List<PersonalizationContext.InteractionSnapshot> interactions) {
        return new PersonalizationContext(1L, profileLearningStyle, 0.5, 0.5, 0.0, 0.0, 0.0, favoriteExampleType,
                List.of(), List.of(), List.of(), interactions, List.of(), List.of(), List.of(),
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    @Test
    void favoriteExampleTypeProjectYieldsProjectBasedStyle() {
        LearningStyleAnalyzer.Result result = analyzer.analyze(context("PROJECT", null, List.of()));

        assertThat(result.style()).isEqualTo(LearningStyleAnalyzer.Style.PROJECT_BASED);
    }

    @Test
    void dominantQuizLessonTypeYieldsInteractiveStyle() {
        List<PersonalizationContext.InteractionSnapshot> interactions = List.of(
                interaction("QUIZ"), interaction("QUIZ"), interaction("READING"));

        LearningStyleAnalyzer.Result result = analyzer.analyze(context(null, null, interactions));

        assertThat(result.style()).isEqualTo(LearningStyleAnalyzer.Style.INTERACTIVE);
        assertThat(result.lessonTypeDistribution()).containsEntry("QUIZ", 2L);
    }

    @Test
    void noSignalsFallsBackToInteractiveStyleWithLowConfidence() {
        LearningStyleAnalyzer.Result result = analyzer.analyze(context(null, null, List.of()));

        assertThat(result.style()).isEqualTo(LearningStyleAnalyzer.Style.INTERACTIVE);
        assertThat(result.confidence().value()).isEqualTo(0.2);
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
