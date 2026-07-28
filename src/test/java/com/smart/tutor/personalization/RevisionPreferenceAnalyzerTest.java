package com.smart.tutor.personalization;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RevisionPreferenceAnalyzerTest {

    private final RevisionPreferenceAnalyzer analyzer = new RevisionPreferenceAnalyzer();

    private PersonalizationContext.TutorSessionSnapshot session(LocalDateTime started) {
        return new PersonalizationContext.TutorSessionSnapshot("tutor-1", "COMPLETED", 100.0, started,
                started.plusMinutes(20));
    }

    private PersonalizationContext context(List<PersonalizationContext.TutorSessionSnapshot> sessions,
                                            List<String> weakConcepts) {
        return new PersonalizationContext(1L, "VISUAL", 0.5, 0.5, 0.0, 0.0, 0.0, null, List.of(), weakConcepts,
                sessions, List.of(), List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    @Test
    void sessionsLessThanADayApartYieldImmediateRevision() {
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 9, 0);
        List<PersonalizationContext.TutorSessionSnapshot> sessions = List.of(session(start),
                session(start.plusHours(10)));

        RevisionPreferenceAnalyzer.Result result = analyzer.analyze(context(sessions, List.of()));

        assertThat(result.frequency()).isEqualTo(RevisionPreferenceAnalyzer.RevisionFrequency.IMMEDIATE);
    }

    @Test
    void sessionsAboutAWeekApartYieldWeeklyRevision() {
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 9, 0);
        List<PersonalizationContext.TutorSessionSnapshot> sessions = List.of(session(start),
                session(start.plusDays(5)));

        RevisionPreferenceAnalyzer.Result result = analyzer.analyze(context(sessions, List.of()));

        assertThat(result.frequency()).isEqualTo(RevisionPreferenceAnalyzer.RevisionFrequency.WEEKLY);
    }

    @Test
    void sessionsFarApartYieldPeriodicRevision() {
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 9, 0);
        List<PersonalizationContext.TutorSessionSnapshot> sessions = List.of(session(start),
                session(start.plusDays(20)));

        RevisionPreferenceAnalyzer.Result result = analyzer.analyze(context(sessions, List.of()));

        assertThat(result.frequency()).isEqualTo(RevisionPreferenceAnalyzer.RevisionFrequency.PERIODIC);
    }

    @Test
    void fewerThanTwoSessionsYieldsLowConfidence() {
        RevisionPreferenceAnalyzer.Result result = analyzer.analyze(context(List.of(), List.of()));

        assertThat(result.confidence().value()).isEqualTo(0.2);
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
