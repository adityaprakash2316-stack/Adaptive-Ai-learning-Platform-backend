package com.smart.tutor.learningpath;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LearningPathAuditServiceTest {

    @Mock
    private LearningPathAuditRepository repository;

    private LearningPathAuditService service;

    @BeforeEach
    void setUp() {
        service = new LearningPathAuditService(repository);
    }

    private LearningPathContext context() {
        return new LearningPathContext(1L, LearningAnalyticsScore.Band.MEDIUM, 60.0, 5.0, 70.0, 65.0, "STEADY",
                "MODERATE", 30, "ACHIEVEMENT", RecommendationResult.Priority.MEDIUM, List.of(), List.of(),
                KnowledgeGapScore.Band.HIGH, 50.0, List.of(), List.of(), DifficultyLevel.CHALLENGING, 55.0,
                List.of(), List.of(), 3.5, 4.0, 5, List.of());
    }

    private GoalRecommendation recommendation() {
        LearningPathStep step = LearningPathStep.of(1, "Loops", true, "PENDING");
        LearningPath path = LearningPath.of("path-1", "goal-1", List.of(step), LocalDate.now().plusDays(7));
        RoadmapStage stage = RoadmapStage.of(1, "SHORT_TERM", List.of("Loops"), List.of(path), LocalDate.now(),
                LocalDate.now().plusDays(7));
        RoadmapSummary roadmapSummary = RoadmapSummary.of("Roadmap headline", List.of());
        LearningRoadmap roadmap = LearningRoadmap.of("roadmap-1", 1L, List.of(stage), roadmapSummary);
        return GoalRecommendation.of(List.of(), roadmap, List.of(), List.of(), List.of(),
                LocalDate.now().plusDays(7), "explanation");
    }

    @Test
    void recordMapsContextAndRecommendationOntoLearningPathAuditAndSaves() {
        when(repository.save(any(LearningPathAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LearningPathAudit saved = service.record("learning-path-1", context(), recommendation());

        ArgumentCaptor<LearningPathAudit> captor = ArgumentCaptor.forClass(LearningPathAudit.class);
        verify(repository).save(captor.capture());
        LearningPathAudit audit = captor.getValue();

        assertThat(audit.getLearningPathId()).isEqualTo("learning-path-1");
        assertThat(audit.getStudentId()).isEqualTo(1L);
        assertThat(audit.getAnalyticsMasteryBand()).isEqualTo("MEDIUM");
        assertThat(audit.getGapSeverityBand()).isEqualTo("HIGH");
        assertThat(audit.getRecommendationPriority()).isEqualTo("MEDIUM");
        assertThat(audit.getDifficultyLevel()).isEqualTo("CHALLENGING");
        assertThat(audit.getStepCount()).isEqualTo(1);
        assertThat(saved).isSameAs(audit);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new LearningPathAudit()));

        List<LearningPathAudit> audits = service.forStudent(1L);

        assertThat(audits).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recentDelegatesToRepositoryTop50Query() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new LearningPathAudit()));

        List<LearningPathAudit> audits = service.recent();

        assertThat(audits).hasSize(1);
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }

    @Test
    void recordRejectsNullArguments() {
        assertThatThrownBy(() -> service.record(null, context(), recommendation()))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record("learning-path-1", null, recommendation()))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record("learning-path-1", context(), null))
                .isInstanceOf(NullPointerException.class);
    }
}
