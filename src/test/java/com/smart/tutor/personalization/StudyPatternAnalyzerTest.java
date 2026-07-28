package com.smart.tutor.personalization;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StudyPatternAnalyzerTest {

    private final StudyPatternAnalyzer analyzer = new StudyPatternAnalyzer();

    private PersonalizationContext.TutorSessionSnapshot session(LocalDateTime started, LocalDateTime ended) {
        return new PersonalizationContext.TutorSessionSnapshot("tutor-1", "COMPLETED", 100.0, started, ended);
    }

    private PersonalizationContext context(List<PersonalizationContext.TutorSessionSnapshot> sessions,
                                            double studyFrequency) {
        return new PersonalizationContext(1L, "VISUAL", 0.5, 0.5, 0.0, 0.0, studyFrequency, null, List.of(),
                List.of(), sessions, List.of(), List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    @Test
    void noSessionsYieldsUnknownTimeOfDayAndZeroFrequency() {
        StudyPatternAnalyzer.Result result = analyzer.analyze(context(List.of(), 0.0));

        assertThat(result.preferredTimeOfDay()).isEqualTo(StudyPatternAnalyzer.TimeOfDay.UNKNOWN);
        assertThat(result.sessionFrequencyPerWeek()).isZero();
    }

    @Test
    void averageSessionDurationComputedFromStartAndEndTimestamps() {
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 9, 0);
        LocalDateTime end = start.plusMinutes(30);
        List<PersonalizationContext.TutorSessionSnapshot> sessions = List.of(session(start, end));

        StudyPatternAnalyzer.Result result = analyzer.analyze(context(sessions, 0.0));

        assertThat(result.averageSessionDurationMinutes()).isEqualTo(30.0);
        assertThat(result.preferredTimeOfDay()).isEqualTo(StudyPatternAnalyzer.TimeOfDay.MORNING);
    }

    @Test
    void studyFrequencyFromProfileIsUsedWhenPresent() {
        StudyPatternAnalyzer.Result result = analyzer.analyze(context(List.of(), 1.0));

        assertThat(result.sessionFrequencyPerWeek()).isEqualTo(7.0);
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
