package com.smart.tutor.controller;

import com.smart.tutor.adaptation.AdaptationContext;
import com.smart.tutor.adaptation.AdaptationMapper;
import com.smart.tutor.adaptation.AdaptationMetrics;
import com.smart.tutor.adaptation.AdaptationResult;
import com.smart.tutor.adaptation.AdaptationService;
import com.smart.tutor.adaptation.AdaptationState;
import com.smart.tutor.adaptation.AdaptationStatistics;
import com.smart.tutor.adaptation.AdaptationSummary;
import com.smart.tutor.adaptation.BehaviorTimelineUpdater;
import com.smart.tutor.adaptation.FeatureStoreUpdater;
import com.smart.tutor.adaptation.KnowledgeGraphUpdater;
import com.smart.tutor.adaptation.LearningProfileUpdater;
import com.smart.tutor.adaptation.MemoryUpdater;
import com.smart.tutor.adaptation.dto.AdaptationDTO;
import com.smart.tutor.adaptation.dto.AdaptationUpdateRequest;
import com.smart.tutor.model.AdaptationHistory;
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
class AdaptationControllerTest {

    @Mock
    private AdaptationService adaptationService;
    @Mock
    private AdaptationMapper mapper;

    private AdaptationController controller;

    @BeforeEach
    void setUp() {
        controller = new AdaptationController(adaptationService, mapper);
    }

    private AdaptationUpdateRequest updateRequest() {
        return new AdaptationUpdateRequest("tutor-1", 10L, 20L, "interaction-1", 0.6, 0.6, 0.6,
                "INFERRED", "CORRECT", "feedback-1", 0.8, 1.0, 1.0, List.of("strength"), List.of("weakness"),
                10, 5, 0.5, 6, 4, 3, "RUNNING", 15L);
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

    private AdaptationDTO dto() {
        return new AdaptationDTO("adaptation-tutor-1", 10L, "tutor-1", "PROFICIENT", 0.8, 0.6, 0.6,
                List.of("strength"), List.of("weakness"), 6, 4, 99L, 5L,
                List.of("overallSessionPerformance"), "headline", List.of(), LocalDateTime.now());
    }

    @Test
    void updateBuildsAdaptationContextAndDelegatesToAdaptationService() {
        AdaptationDTO expectedDto = dto();
        when(adaptationService.update(any(AdaptationContext.class))).thenReturn(result());
        when(mapper.toDto(result())).thenReturn(expectedDto);

        var response = controller.update(updateRequest());

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(expectedDto);

        ArgumentCaptor<AdaptationContext> captor = ArgumentCaptor.forClass(AdaptationContext.class);
        verify(adaptationService).update(captor.capture());
        assertThat(captor.getValue().tutorSessionId()).isEqualTo("tutor-1");
        assertThat(captor.getValue().studentId()).isEqualTo(10L);
        assertThat(captor.getValue().feedbackId()).isEqualTo("feedback-1");
        assertThat(captor.getValue().responsesRecorded()).isEqualTo(3);
    }

    @Test
    void updateBuildsSelfReportedConfidenceWhenSourceIsSelfReported() {
        AdaptationUpdateRequest selfReported = new AdaptationUpdateRequest("tutor-1", 10L, 20L, "interaction-1",
                0.6, 0.6, 0.6, "SELF_REPORTED", "CORRECT", "feedback-1", 0.8, 1.0, 1.0,
                List.of(), List.of(), 10, 5, 0.5, 6, 4, 3, "RUNNING", 15L);
        when(adaptationService.update(any(AdaptationContext.class))).thenReturn(result());
        when(mapper.toDto(result())).thenReturn(dto());

        controller.update(selfReported);

        ArgumentCaptor<AdaptationContext> captor = ArgumentCaptor.forClass(AdaptationContext.class);
        verify(adaptationService).update(captor.capture());
        assertThat(captor.getValue().confidence().source())
                .isEqualTo(com.smart.tutor.interaction.InteractionConfidence.Source.SELF_REPORTED);
    }

    @Test
    void historyDelegatesToAdaptationServiceHistoryForStudent() {
        when(adaptationService.historyForStudent(10L)).thenReturn(List.of(new AdaptationHistory()));

        var response = controller.history(10L);

        assertThat(response.getBody()).hasSize(1);
        verify(adaptationService).historyForStudent(10L);
    }

    @Test
    void metricsDelegatesToAdaptationServiceMetricsSnapshot() {
        AdaptationMetrics.AdaptationMetricsSnapshot snapshot = new AdaptationMetrics.AdaptationMetricsSnapshot(
                10, 2, 2, 2, 2, 2, 5, 3, 0.6);
        when(adaptationService.metricsSnapshot()).thenReturn(snapshot);

        var response = controller.metrics();

        assertThat(response.getBody()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToAdaptationServiceStatistics() {
        AdaptationStatistics statistics = new AdaptationStatistics(0, 0.0, Map.of());
        when(adaptationService.statistics()).thenReturn(statistics);

        var response = controller.statistics();

        assertThat(response.getBody()).isSameAs(statistics);
    }
}
