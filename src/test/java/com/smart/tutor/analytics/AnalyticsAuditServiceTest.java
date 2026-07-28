package com.smart.tutor.analytics;

import com.smart.tutor.model.AnalyticsAudit;
import com.smart.tutor.repository.AnalyticsAuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsAuditServiceTest {

    @Mock
    private AnalyticsAuditRepository repository;

    private AnalyticsAuditService service;

    @BeforeEach
    void setUp() {
        service = new AnalyticsAuditService(repository);
    }

    private LearningAnalyticsContext context() {
        LearningAnalyticsContext.InteractionSnapshot interaction = new LearningAnalyticsContext.InteractionSnapshot(
                0.5, 0.5, 0.5, 0.5, 0.5, "CORRECT", "QUIZ", LocalDateTime.now());
        LearningAnalyticsContext.TutorSessionSnapshot session = new LearningAnalyticsContext.TutorSessionSnapshot(
                "tutor-1", "COMPLETED", 100.0, LocalDateTime.now(), LocalDateTime.now());
        return new LearningAnalyticsContext(1L, "VISUAL", 0.5, 0.5, List.of(), List.of(), List.of(session),
                List.of(interaction, interaction), List.of(), List.of(), List.of(), List.of());
    }

    private LearningAnalyticsResult result() {
        LearningAnalyticsTrend trend = LearningAnalyticsTrend.of("metric", List.of());
        LearningAnalyticsScore score = LearningAnalyticsScore.of(0.5);
        return new LearningAnalyticsResult(
                new LearningVelocityAnalyzer.Result(score, trend, 1.0),
                new MasteryProgressAnalyzer.Result(score, trend, Map.of()),
                new EngagementAnalyzer.Result(score, trend, 1.0),
                new AccuracyAnalyzer.Result(score, trend, 1.0),
                new ConfidenceAnalyzer.Result(score, trend, 1.0),
                new RetentionAnalyzer.Result(score, trend, 0.0),
                Map.of(),
                List.of(LearningAnalyticsInsight.of(LearningAnalyticsInsight.Type.LONG_TERM_PROGRESS, "desc", null)));
    }

    @Test
    void recordCapturesInputCountsFromContextAndInsightCountFromResult() {
        when(repository.save(any(AnalyticsAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.record("analytics-1", context(), result());

        ArgumentCaptor<AnalyticsAudit> captor = ArgumentCaptor.forClass(AnalyticsAudit.class);
        verify(repository).save(captor.capture());
        AnalyticsAudit audit = captor.getValue();

        assertThat(audit.getAnalyticsId()).isEqualTo("analytics-1");
        assertThat(audit.getStudentId()).isEqualTo(1L);
        assertThat(audit.getTutorSessionCount()).isEqualTo(1);
        assertThat(audit.getInteractionCount()).isEqualTo(2);
        assertThat(audit.getFeedbackCount()).isZero();
        assertThat(audit.getAdaptationCount()).isZero();
        assertThat(audit.getDiagnosisCount()).isZero();
        assertThat(audit.getBehaviorCount()).isZero();
        assertThat(audit.getInsightCount()).isEqualTo(1);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new AnalyticsAudit()));

        List<AnalyticsAudit> result = service.forStudent(1L);

        assertThat(result).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recentDelegatesToRepositoryTop50Query() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new AnalyticsAudit()));

        List<AnalyticsAudit> result = service.recent();

        assertThat(result).hasSize(1);
    }

    @Test
    void recordRejectsNullArguments() {
        assertThatThrownBy(() -> service.record(null, context(), result()))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record("analytics-1", null, result()))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record("analytics-1", context(), null))
                .isInstanceOf(NullPointerException.class);
    }
}
