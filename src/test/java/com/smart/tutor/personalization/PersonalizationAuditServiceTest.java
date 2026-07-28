package com.smart.tutor.personalization;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.model.PersonalizationAudit;
import com.smart.tutor.repository.PersonalizationAuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonalizationAuditServiceTest {

    @Mock
    private PersonalizationAuditRepository repository;

    private PersonalizationAuditService service;

    @BeforeEach
    void setUp() {
        service = new PersonalizationAuditService(repository);
    }

    private PersonalizationContext context() {
        return new PersonalizationContext(1L, "VISUAL", 0.5, 0.5, 0.0, 0.0, 0.0, null, List.of(), List.of(),
                List.of(new PersonalizationContext.TutorSessionSnapshot("tutor-1", "COMPLETED", 100.0, null, null)),
                List.of(), List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, 3);
    }

    private PersonalizationResult result() {
        PersonalizationConfidence confidence = PersonalizationConfidence.of(0.6);
        return new PersonalizationResult(
                new LearningStyleAnalyzer.Result(LearningStyleAnalyzer.Style.VISUAL, confidence, Map.of()),
                new StudyPatternAnalyzer.Result(StudyPatternAnalyzer.TimeOfDay.MORNING, 3.0, 25.0, 0.7, Map.of(), StudyPatternAnalyzer.TimeOfDay.MORNING, confidence),
                new PacePreferenceAnalyzer.Result(PacePreferenceAnalyzer.Pace.MODERATE, confidence, 0.5),
                new RevisionPreferenceAnalyzer.Result(RevisionPreferenceAnalyzer.RevisionFrequency.WEEKLY,
                        confidence, 100.0),
                new InteractionPreferenceAnalyzer.Result(InteractionPreferenceAnalyzer.InteractionStyle.PRACTICE_DRIVEN,
                        InteractionPreferenceAnalyzer.ExplanationStyle.DETAILED,
                        InteractionPreferenceAnalyzer.AssessmentStyle.QUIZ_BASED,
                        InteractionPreferenceAnalyzer.MotivationPattern.GOAL_ORIENTED, confidence, Map.of()),
                PersonalizationAnalyzer.Difficulty.BALANCED,
                List.of(PersonalizationPreference.of(PersonalizationPreference.Dimension.PACE, "MODERATE",
                        confidence, "rationale")),
                List.of());
    }

    @Test
    void recordMapsContextCountsAndPreferenceCountOntoAuditAndSaves() {
        when(repository.save(any(PersonalizationAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PersonalizationAudit saved = service.record("personalization-1-100", context(), result());

        ArgumentCaptor<PersonalizationAudit> captor = ArgumentCaptor.forClass(PersonalizationAudit.class);
        verify(repository).save(captor.capture());
        PersonalizationAudit audit = captor.getValue();

        assertThat(audit.getProfileId()).isEqualTo("personalization-1-100");
        assertThat(audit.getStudentId()).isEqualTo(1L);
        assertThat(audit.getTutorSessionCount()).isEqualTo(1);
        assertThat(audit.getAnalyticsInsightCount()).isEqualTo(3);
        assertThat(audit.getPreferenceCount()).isEqualTo(1);
        assertThat(saved).isSameAs(audit);
    }

    @Test
    void recordRejectsNullArguments() {
        PersonalizationContext context = context();
        PersonalizationResult result = result();

        assertThatThrownBy(() -> service.record(null, context, result)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record("id", null, result)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record("id", context, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new PersonalizationAudit()));

        List<PersonalizationAudit> result = service.forStudent(1L);

        assertThat(result).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recentDelegatesToRepositoryTop50Query() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new PersonalizationAudit()));

        List<PersonalizationAudit> result = service.recent();

        assertThat(result).hasSize(1);
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }
}
