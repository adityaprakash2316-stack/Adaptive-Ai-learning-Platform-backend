package com.smart.tutor.adaptation;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.feedback.FeedbackConfidence;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LearningProfileUpdaterTest {

    @Mock
    private StudentLearningProfileRepository repository;

    private LearningProfileUpdater updater;

    @BeforeEach
    void setUp() {
        updater = new LearningProfileUpdater(repository);
    }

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
    void createsNewProfileWhenNoneExistsForStudent() {
        when(repository.findByStudentId(10L)).thenReturn(Optional.empty());
        when(repository.save(any(StudentLearningProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LearningProfileUpdater.ProfileChanges changes = updater.update(context(), profile());

        assertThat(changes.studentId()).isEqualTo(10L);
        assertThat(changes.strongConcepts()).contains("Strong recall");
        assertThat(changes.weakConcepts()).contains("Base cases");
    }

    @Test
    void nudgesExistingMotivationAndPersistenceTowardSessionSignal() {
        StudentLearningProfile existing = new StudentLearningProfile();
        existing.setStudentId(10L);
        existing.setMotivationScore(0.2);
        existing.setPersistenceScore(0.2);
        when(repository.findByStudentId(10L)).thenReturn(Optional.of(existing));
        when(repository.save(any(StudentLearningProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LearningProfileUpdater.ProfileChanges changes = updater.update(context(), profile());

        assertThat(changes.motivationScoreBefore()).isEqualTo(0.2);
        assertThat(changes.motivationScoreAfter()).isGreaterThan(0.2);
        assertThat(changes.persistenceScoreBefore()).isEqualTo(0.2);
        assertThat(changes.persistenceScoreAfter()).isGreaterThan(0.2);
    }

    @Test
    void mergesStrongAndWeakConceptsWithoutDuplicates() {
        StudentLearningProfile existing = new StudentLearningProfile();
        existing.setStudentId(10L);
        existing.setStrongConcepts(List.of("Strong recall"));
        existing.setWeakConcepts(List.of("Base cases"));
        when(repository.findByStudentId(10L)).thenReturn(Optional.of(existing));
        when(repository.save(any(StudentLearningProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LearningProfileUpdater.ProfileChanges changes = updater.update(context(), profile());

        assertThat(changes.strongConcepts()).containsExactly("Strong recall");
        assertThat(changes.weakConcepts()).containsExactly("Base cases");
    }
}
