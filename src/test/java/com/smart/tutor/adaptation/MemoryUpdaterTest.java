package com.smart.tutor.adaptation;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.feedback.FeedbackConfidence;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MemoryUpdaterTest {

    private final MemoryUpdater updater = new MemoryUpdater();

    private AdaptationContext context() {
        InteractionScore mid = InteractionScore.of(0.6);
        return new AdaptationContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), InteractionEvaluation.CorrectnessLevel.CORRECT,
                "feedback-1", new FeedbackConfidence(0.8, 1.0, 1.0), List.of("Strong recall"),
                List.of("Base cases"), 10, 5, 0.5, 6, 4, 3, TutorStatus.RUNNING, 15L);
    }

    private AdaptationProfile profile() {
        return new AdaptationProfile(0.8, 0.8, 0.8, 0.8, 0.8, AdaptationState.PROFICIENT,
                List.of("Strong recall"), List.of("Base cases"), List.of());
    }

    @Test
    void buildsMemorySummaryFromContextAndProfile() {
        MemoryUpdater.MemorySummary summary = updater.update(context(), profile());

        assertThat(summary.studentId()).isEqualTo(10L);
        assertThat(summary.tutorSessionId()).isEqualTo("tutor-1");
        assertThat(summary.state()).isEqualTo(AdaptationState.PROFICIENT);
        assertThat(summary.overallSessionPerformance()).isEqualTo(0.8);
        assertThat(summary.recentStrengths()).containsExactly("Strong recall");
        assertThat(summary.recentImprovementAreas()).containsExactly("Base cases");
        assertThat(summary.conversationTurnCount()).isEqualTo(6);
        assertThat(summary.lessonDeliveryCount()).isEqualTo(4);
    }
}
