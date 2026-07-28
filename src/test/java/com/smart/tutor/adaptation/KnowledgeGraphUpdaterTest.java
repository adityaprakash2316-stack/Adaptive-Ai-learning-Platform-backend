package com.smart.tutor.adaptation;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.feedback.FeedbackConfidence;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGraphUpdaterTest {

    private final KnowledgeGraphUpdater updater = new KnowledgeGraphUpdater();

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
    void buildsGraphChangesFromProfileStrengthsAndImprovementAreas() {
        KnowledgeGraphUpdater.GraphChanges changes = updater.update(context(), profile());

        assertThat(changes.studentId()).isEqualTo(10L);
        assertThat(changes.conceptsReinforced()).containsExactly("Strong recall");
        assertThat(changes.conceptsFlaggedWeak()).containsExactly("Base cases");
        assertThat(changes.edgesTouched()).isEqualTo(2);
    }

    @Test
    void edgesTouchedIsZeroWhenNoStrengthsOrImprovementAreas() {
        AdaptationProfile emptyProfile = new AdaptationProfile(0.5, 0.5, 0.5, 0.5, 0.5,
                AdaptationState.PROGRESSING, List.of(), List.of(), List.of());

        KnowledgeGraphUpdater.GraphChanges changes = updater.update(context(), emptyProfile);

        assertThat(changes.edgesTouched()).isZero();
    }
}
