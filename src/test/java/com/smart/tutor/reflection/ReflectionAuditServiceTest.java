package com.smart.tutor.reflection;

import com.smart.tutor.model.ReflectionAudit;
import com.smart.tutor.repository.ReflectionAuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReflectionAuditServiceTest {

    @Mock
    private ReflectionAuditRepository repository;

    private ReflectionAuditService service;

    @BeforeEach
    void setUp() {
        service = new ReflectionAuditService(repository);
    }

    @Test
    void recordMapsContextCountsOntoReflectionAuditAndSaves() {
        when(repository.save(any(ReflectionAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ReflectionContext context = ReflectionTestFixtures.context(1L);
        DecisionEvaluator decisionEvaluator = new DecisionEvaluator(new RecommendationEvaluator(),
                new DifficultyEvaluator(), new LearningPathEvaluator(), new GoalAchievementEvaluator(),
                new StudentProgressEvaluator(), new LearningEffectivenessEvaluator());
        ReflectionResult result = decisionEvaluator.evaluate(context);

        ReflectionAudit saved = service.record("reflection-1-100", context, result);

        ArgumentCaptor<ReflectionAudit> captor = ArgumentCaptor.forClass(ReflectionAudit.class);
        verify(repository).save(captor.capture());
        ReflectionAudit audit = captor.getValue();

        assertThat(audit.getReflectionId()).isEqualTo("reflection-1-100");
        assertThat(audit.getStudentId()).isEqualTo(1L);
        assertThat(audit.getInteractionCount()).isEqualTo(context.interactions().size());
        assertThat(audit.getFeedbackCount()).isEqualTo(context.feedbackEntries().size());
        assertThat(audit.getInsightCount()).isEqualTo(result.insights().size());
        assertThat(saved).isSameAs(audit);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new ReflectionAudit()));

        List<ReflectionAudit> result = service.forStudent(1L);

        assertThat(result).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }
}
