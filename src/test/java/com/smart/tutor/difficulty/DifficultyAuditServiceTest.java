package com.smart.tutor.difficulty;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DifficultyAuditServiceTest {

    @Mock
    private DifficultyAuditRepository repository;

    private DifficultyAuditService service;

    @BeforeEach
    void setUp() {
        service = new DifficultyAuditService(repository);
    }

    private DifficultyContext context() {
        return new DifficultyContext(1L, com.smart.tutor.analytics.LearningAnalyticsScore.Band.MEDIUM, 0.5,
                com.smart.tutor.analytics.LearningAnalyticsScore.Band.MEDIUM, 0.5,
                com.smart.tutor.analytics.LearningAnalyticsScore.Band.MEDIUM, 0.5,
                com.smart.tutor.analytics.LearningAnalyticsScore.Band.MEDIUM, 0.5,
                com.smart.tutor.knowledgegap.KnowledgeGapScore.Band.MEDIUM, 0.3, 2, 1, 3, 4,
                com.smart.tutor.recommendation.RecommendationResult.Priority.MEDIUM, "MODERATE", "STEADY", 0.5,
                "BALANCED", List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }

    private DifficultyRecommendation recommendation() {
        List<DifficultyAdjustment> adjustments = List.of(
                DifficultyAdjustment.of(DifficultyAdjustment.Source.LEARNING_PACE,
                        DifficultyAdjustment.Direction.MAINTAIN, 0.5, "pace reason"),
                DifficultyAdjustment.of(DifficultyAdjustment.Source.CHALLENGE_LEVEL,
                        DifficultyAdjustment.Direction.INCREASE, 0.7, "challenge reason"));
        return DifficultyRecommendation.of(DifficultyLevel.MODERATE, DifficultyScore.of(0.5),
                DifficultyConfidence.of(0.6), adjustments, "explanation text");
    }

    @Test
    void recordMapsContextCountsAndAdjustmentCountOntoAuditAndSaves() {
        when(repository.save(any(DifficultyAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DifficultyAudit saved = service.record("difficulty-1-100", context(), recommendation());

        ArgumentCaptor<DifficultyAudit> captor = ArgumentCaptor.forClass(DifficultyAudit.class);
        verify(repository).save(captor.capture());
        DifficultyAudit audit = captor.getValue();

        assertThat(audit.getDifficultyId()).isEqualTo("difficulty-1-100");
        assertThat(audit.getStudentId()).isEqualTo(1L);
        assertThat(audit.getInteractionCount()).isZero();
        assertThat(audit.getFeedbackCount()).isZero();
        assertThat(audit.getAdaptationCount()).isZero();
        assertThat(audit.getTutorSessionCount()).isZero();
        assertThat(audit.getGapMasteryGapCount()).isEqualTo(2);
        assertThat(audit.getGapForgottenConceptCount()).isEqualTo(1);
        assertThat(audit.getGapPrerequisiteGapCount()).isEqualTo(4);
        assertThat(audit.getGapRevisionNeedCount()).isEqualTo(3);
        assertThat(audit.getAdjustmentCount()).isEqualTo(2);
        assertThat(saved).isSameAs(audit);
    }

    @Test
    void recordRejectsNullArguments() {
        DifficultyContext context = context();
        DifficultyRecommendation recommendation = recommendation();

        assertThatThrownBy(() -> service.record(null, context, recommendation))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record("id", null, recommendation))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record("id", context, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new DifficultyAudit()));

        List<DifficultyAudit> auditList = service.forStudent(1L);

        assertThat(auditList).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recentDelegatesToRepositoryTop50Query() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new DifficultyAudit()));

        List<DifficultyAudit> auditList = service.recent();

        assertThat(auditList).hasSize(1);
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }
}
