package com.smart.tutor.adaptation;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.feedback.FeedbackConfidence;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.repository.StudentBehaviorRepository;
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
class BehaviorTimelineUpdaterTest {

    @Mock
    private StudentBehaviorRepository repository;

    private BehaviorTimelineUpdater updater;

    @BeforeEach
    void setUp() {
        updater = new BehaviorTimelineUpdater(repository);
    }

    private AdaptationContext context() {
        InteractionScore mid = InteractionScore.of(0.6);
        return new AdaptationContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), InteractionEvaluation.CorrectnessLevel.CORRECT,
                "feedback-1", new FeedbackConfidence(0.8, 1.0, 1.0), List.of(), List.of(),
                10, 5, 0.5, 6, 4, 3, TutorStatus.RUNNING, 15L);
    }

    private AdaptationProfile profile() {
        return new AdaptationProfile(0.8, 0.8, 0.8, 0.8, 0.8, AdaptationState.PROFICIENT,
                List.of(), List.of(), List.of());
    }

    @Test
    void persistsAdaptationSourcedBehaviorRow() {
        when(repository.save(any(StudentBehavior.class))).thenAnswer(invocation -> {
            StudentBehavior saved = invocation.getArgument(0);
            saved.setId(99L);
            return saved;
        });

        BehaviorTimelineUpdater.TimelineEntry entry = updater.update(context(), profile());

        assertThat(entry.behaviorId()).isEqualTo(99L);
        assertThat(entry.studentId()).isEqualTo(10L);
        assertThat(entry.tutorSessionId()).isEqualTo("tutor-1");
        assertThat(entry.state()).isEqualTo(AdaptationState.PROFICIENT);
        assertThat(entry.overallSessionPerformance()).isEqualTo(0.8);

        ArgumentCaptor<StudentBehavior> captor = ArgumentCaptor.forClass(StudentBehavior.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getSource()).isEqualTo("ADAPTATION");
        assertThat(captor.getValue().getStudentId()).isEqualTo(10L);
        assertThat(captor.getValue().getSessionId()).isEqualTo(20L);
        assertThat(captor.getValue().getBehaviorPrediction()).isEqualTo("PROFICIENT");
    }
}
