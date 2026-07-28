package com.smart.tutor.adaptation;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.feedback.FeedbackConfidence;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.model.FeatureStore;
import com.smart.tutor.repository.FeatureStoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeatureStoreUpdaterTest {

    @Mock
    private FeatureStoreRepository repository;

    private FeatureStoreUpdater updater;

    @BeforeEach
    void setUp() {
        updater = new FeatureStoreUpdater(repository);
    }

    private AdaptationContext context(int responsesRecorded) {
        InteractionScore mid = InteractionScore.of(0.6);
        return new AdaptationContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), InteractionEvaluation.CorrectnessLevel.CORRECT,
                "feedback-1", new FeedbackConfidence(0.8, 1.0, 1.0), List.of(), List.of(),
                10, 5, 0.5, 6, 4, responsesRecorded, TutorStatus.RUNNING, 15L);
    }

    private AdaptationProfile profile() {
        return new AdaptationProfile(0.8, 0.8, 0.8, 0.8, 0.8, AdaptationState.PROFICIENT,
                List.of(), List.of(), List.of());
    }

    private BehaviorTimelineUpdater.TimelineEntry timelineEntry() {
        return new BehaviorTimelineUpdater.TimelineEntry(99L, 10L, "tutor-1", AdaptationState.PROFICIENT,
                0.8, LocalDateTime.now());
    }

    @Test
    void persistsFeatureStoreRowLinkedToBehaviorId() {
        when(repository.save(any(FeatureStore.class))).thenAnswer(invocation -> {
            FeatureStore saved = invocation.getArgument(0);
            saved.setId(5L);
            return saved;
        });

        FeatureStoreUpdater.FeatureUpdate update = updater.update(context(3), profile(), timelineEntry());

        assertThat(update.studentId()).isEqualTo(10L);
        assertThat(update.featureStoreId()).isEqualTo(5L);
        assertThat(update.featuresUpdated()).contains("overallSessionPerformance", "accuracyValue");
        assertThat(update.qualityScore()).isEqualTo(1.0);

        ArgumentCaptor<FeatureStore> captor = ArgumentCaptor.forClass(FeatureStore.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getBehaviorId()).isEqualTo(99L);
        assertThat(captor.getValue().getStudentId()).isEqualTo(10L);
        assertThat(captor.getValue().getFeatureVectorJson()).contains("overallSessionPerformance");
    }

    @Test
    void qualityScoreIsReducedWhenFewResponsesRecorded() {
        when(repository.save(any(FeatureStore.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FeatureStoreUpdater.FeatureUpdate update = updater.update(context(1), profile(), timelineEntry());

        assertThat(update.qualityScore()).isLessThan(1.0);
    }
}
