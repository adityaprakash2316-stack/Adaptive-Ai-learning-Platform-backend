package com.smart.tutor.adaptation;

import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.repository.AdaptationHistoryRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdaptationHistoryServiceTest {

    @Mock
    private AdaptationHistoryRepository repository;

    private AdaptationHistoryService service;

    @BeforeEach
    void setUp() {
        service = new AdaptationHistoryService(repository);
    }

    private AdaptationResult result() {
        LearningProfileUpdater.ProfileChanges profileChanges = new LearningProfileUpdater.ProfileChanges(
                10L, "DEEP_LEARNER", 0.5, 0.6, 0.5, 0.6, List.of("strength"), List.of("weakness"));
        MemoryUpdater.MemorySummary memorySummary = new MemoryUpdater.MemorySummary(10L, "tutor-1",
                AdaptationState.PROFICIENT, 0.8, List.of("strength"), List.of("weakness"), 6, 4);
        KnowledgeGraphUpdater.GraphChanges graphChanges = new KnowledgeGraphUpdater.GraphChanges(10L,
                List.of("strength"), List.of("weakness"), 2);
        BehaviorTimelineUpdater.TimelineEntry timelineEntry = new BehaviorTimelineUpdater.TimelineEntry(99L, 10L,
                "tutor-1", AdaptationState.PROFICIENT, 0.8, LocalDateTime.now());
        FeatureStoreUpdater.FeatureUpdate featureUpdate = new FeatureStoreUpdater.FeatureUpdate(10L, 5L,
                List.of("overallSessionPerformance"), 1.0);
        AdaptationSummary summary = AdaptationSummary.of("headline", List.of());
        return AdaptationResult.of("adaptation-tutor-1", profileChanges, memorySummary, graphChanges, timelineEntry,
                featureUpdate, summary, 10L, "tutor-1");
    }

    @Test
    void recordMapsResultFieldsOntoHistoryEntity() {
        when(repository.save(any(AdaptationHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        AdaptationResult result = result();

        AdaptationHistory history = service.record(sessionContext(), result);

        assertThat(history.getAdaptationId()).isEqualTo("adaptation-tutor-1");
        assertThat(history.getTutorSessionId()).isEqualTo("tutor-1");
        assertThat(history.getStudentId()).isEqualTo(10L);
        assertThat(history.getAdaptationState()).isEqualTo("PROFICIENT");
        assertThat(history.getOverallSessionPerformance()).isEqualTo(0.8);
        assertThat(history.getStrengths()).containsExactly("strength");
        assertThat(history.getImprovementAreas()).containsExactly("weakness");
        assertThat(history.getMotivationScoreAfter()).isEqualTo(0.6);
        assertThat(history.getPersistenceScoreAfter()).isEqualTo(0.6);
        assertThat(history.getBehaviorId()).isEqualTo(99L);
        assertThat(history.getFeatureStoreId()).isEqualTo(5L);
        assertThat(history.getAdaptationHeadline()).isEqualTo("headline");

        ArgumentCaptor<AdaptationHistory> captor = ArgumentCaptor.forClass(AdaptationHistory.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(history);
    }

    private AdaptationContext sessionContext() {
        return new AdaptationContext("tutor-1", 10L, 20L, "interaction-1",
                com.smart.tutor.interaction.InteractionScore.of(0.6),
                com.smart.tutor.interaction.InteractionScore.of(0.6),
                com.smart.tutor.interaction.InteractionConfidence.inferred(0.6),
                com.smart.tutor.interaction.InteractionEvaluation.CorrectnessLevel.CORRECT,
                "feedback-1", new com.smart.tutor.feedback.FeedbackConfidence(0.8, 1.0, 1.0),
                List.of("strength"), List.of("weakness"), 10, 5, 0.5, 6, 4, 3,
                com.smart.tutor.adaptive.TutorStatus.RUNNING, 15L);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(new AdaptationHistory()));

        assertThat(service.forStudent(10L)).hasSize(1);
    }

    @Test
    void forSessionDelegatesToRepository() {
        when(repository.findByTutorSessionIdOrderByCreatedAtAsc("tutor-1"))
                .thenReturn(List.of(new AdaptationHistory()));

        assertThat(service.forSession("tutor-1")).hasSize(1);
    }

    @Test
    void recentDelegatesToRepository() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new AdaptationHistory()));

        assertThat(service.recent()).hasSize(1);
    }

    @Test
    void statisticsReturnsEmptyWhenNoAdaptationsRecorded() {
        when(repository.findLatestAdaptationPerSession()).thenReturn(List.of());

        assertThat(service.statistics()).isEqualTo(AdaptationStatistics.empty());
    }

    @Test
    void statisticsAggregatesAveragePerformanceAndStateDistribution() {
        AdaptationHistory proficient = new AdaptationHistory();
        proficient.setAdaptationState("PROFICIENT");
        proficient.setOverallSessionPerformance(0.8);

        AdaptationHistory struggling = new AdaptationHistory();
        struggling.setAdaptationState("STRUGGLING");
        struggling.setOverallSessionPerformance(0.2);

        when(repository.findLatestAdaptationPerSession()).thenReturn(List.of(proficient, struggling));

        AdaptationStatistics statistics = service.statistics();

        assertThat(statistics.totalAdaptationsRecorded()).isEqualTo(2);
        assertThat(statistics.averageSessionPerformance()).isEqualTo(0.5);
        assertThat(statistics.adaptationStateDistribution())
                .isEqualTo(Map.of("PROFICIENT", 1L, "STRUGGLING", 1L));
    }
}
