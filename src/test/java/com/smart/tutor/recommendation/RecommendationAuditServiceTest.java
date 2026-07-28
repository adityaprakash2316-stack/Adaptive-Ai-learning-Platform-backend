package com.smart.tutor.recommendation;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.model.RecommendationAudit;
import com.smart.tutor.repository.RecommendationAuditRepository;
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
class RecommendationAuditServiceTest {

    @Mock
    private RecommendationAuditRepository repository;

    private RecommendationAuditService service;

    @BeforeEach
    void setUp() {
        service = new RecommendationAuditService(repository);
    }

    private RecommendationContext context() {
        return new RecommendationContext(1L, "VISUAL", "MODERATE", "BALANCED", "DETAILED", "VISUAL", "WEEKLY",
                "QUIZ_BASED", "PRACTICE_DRIVEN", "GOAL_ORIENTED", 0.5, "VISUAL", 1.0, 2.0, 3.0, "WORKED_EXAMPLE",
                List.of("Loops"), List.of("Recursion"),
                List.of(new RecommendationContext.TutorSessionSnapshot("tutor-1", "COMPLETED", 100.0, null, null)),
                List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, 3);
    }

    private RecommendationProfile profile() {
        RecommendationScore score = RecommendationScore.of(0.6);
        RecommendationConfidence confidence = RecommendationConfidence.of(0.6);
        RecommendationReason reason = RecommendationReason.of(RecommendationCategory.TOPIC, "code", "description");
        return new RecommendationProfile(
                new TopicRecommendationGenerator.Result(List.of(), confidence),
                new PracticeRecommendationGenerator.Result(List.of(), confidence),
                new RevisionRecommendationGenerator.Result(List.of(), confidence),
                new ResourceRecommendationGenerator.Result(List.of(), confidence),
                score, confidence, List.of(reason));
    }

    @Test
    void recordMapsContextCountsAndReasonCountOntoAuditAndSaves() {
        when(repository.save(any(RecommendationAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RecommendationAudit saved = service.record("recommendation-1-100", context(), profile());

        ArgumentCaptor<RecommendationAudit> captor = ArgumentCaptor.forClass(RecommendationAudit.class);
        verify(repository).save(captor.capture());
        RecommendationAudit audit = captor.getValue();

        assertThat(audit.getRecommendationId()).isEqualTo("recommendation-1-100");
        assertThat(audit.getStudentId()).isEqualTo(1L);
        assertThat(audit.getTutorSessionCount()).isEqualTo(1);
        assertThat(audit.getAnalyticsInsightCount()).isEqualTo(3);
        assertThat(audit.getWeakConceptCount()).isEqualTo(1);
        assertThat(audit.getStrongConceptCount()).isEqualTo(1);
        assertThat(audit.getReasonCount()).isEqualTo(1);
        assertThat(saved).isSameAs(audit);
    }

    @Test
    void recordRejectsNullArguments() {
        RecommendationContext context = context();
        RecommendationProfile profile = profile();

        assertThatThrownBy(() -> service.record(null, context, profile)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record("id", null, profile)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record("id", context, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new RecommendationAudit()));

        List<RecommendationAudit> auditList = service.forStudent(1L);

        assertThat(auditList).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recentDelegatesToRepositoryTop50Query() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new RecommendationAudit()));

        List<RecommendationAudit> auditList = service.recent();

        assertThat(auditList).hasSize(1);
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }
}
