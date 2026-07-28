package com.smart.tutor.knowledgegap;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.recommendation.RecommendationResult;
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
class KnowledgeGapAuditServiceTest {

    @Mock
    private KnowledgeGapAuditRepository repository;

    private KnowledgeGapAuditService service;

    @BeforeEach
    void setUp() {
        service = new KnowledgeGapAuditService(repository);
    }

    private KnowledgeGapContext context() {
        return new KnowledgeGapContext(1L, "BALANCED", "WEEKLY", "QUIZ_BASED", RecommendationResult.Priority.MEDIUM,
                List.of("Recursion"), "VISUAL", List.of("Arrays"), List.of("Recursion"), List.of(), List.of(),
                List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, 3);
    }

    private KnowledgeGapProfile profile() {
        KnowledgeGapReason reason = KnowledgeGapReason.of(KnowledgeGapCategory.WEAK, "code", "description");
        return new KnowledgeGapProfile(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                KnowledgeGapScore.of(0.6), KnowledgeGapConfidence.of(0.6), List.of(reason));
    }

    @Test
    void recordMapsContextCountsAndReasonCountOntoAuditAndSaves() {
        when(repository.save(any(KnowledgeGapAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        KnowledgeGapAudit saved = service.record("gap-1-100", context(), profile());

        ArgumentCaptor<KnowledgeGapAudit> captor = ArgumentCaptor.forClass(KnowledgeGapAudit.class);
        verify(repository).save(captor.capture());
        KnowledgeGapAudit audit = captor.getValue();

        assertThat(audit.getGapId()).isEqualTo("gap-1-100");
        assertThat(audit.getStudentId()).isEqualTo(1L);
        assertThat(audit.getAnalyticsInsightCount()).isEqualTo(3);
        assertThat(audit.getWeakConceptCount()).isEqualTo(1);
        assertThat(audit.getStrongConceptCount()).isEqualTo(1);
        assertThat(audit.getReasonCount()).isEqualTo(1);
        assertThat(saved).isSameAs(audit);
    }

    @Test
    void recordRejectsNullArguments() {
        KnowledgeGapContext context = context();
        KnowledgeGapProfile profile = profile();

        assertThatThrownBy(() -> service.record(null, context, profile)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record("id", null, profile)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record("id", context, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new KnowledgeGapAudit()));

        List<KnowledgeGapAudit> auditList = service.forStudent(1L);

        assertThat(auditList).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recentDelegatesToRepositoryTop50Query() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new KnowledgeGapAudit()));

        List<KnowledgeGapAudit> auditList = service.recent();

        assertThat(auditList).hasSize(1);
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }
}
