package com.smart.tutor.difficulty;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DifficultyProfileTest {

    @Test
    void ofCreatesProfileWithTimestamp() {
        DifficultySummary summary = DifficultySummary.of("Headline.", List.of("Highlight"));

        DifficultyProfile profile = DifficultyProfile.of("difficulty-1", 1L, DifficultyLevel.MODERATE,
                DifficultyScore.of(0.5), DifficultyConfidence.of(0.6), "Explanation.", List.of("Factor"), summary);

        assertThat(profile.difficultyId()).isEqualTo("difficulty-1");
        assertThat(profile.studentId()).isEqualTo(1L);
        assertThat(profile.recommendedDifficulty()).isEqualTo(DifficultyLevel.MODERATE);
        assertThat(profile.supportingFactors()).containsExactly("Factor");
        assertThat(profile.timestamp()).isNotNull();
    }

    @Test
    void constructorRejectsNullStudentId() {
        DifficultySummary summary = DifficultySummary.of("Headline.", List.of());

        assertThatThrownBy(() -> DifficultyProfile.of("difficulty-1", null, DifficultyLevel.EASY,
                DifficultyScore.zero(), DifficultyConfidence.zero(), "Explanation.", List.of(), summary))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorDefaultsNullSupportingFactorsToEmptyList() {
        DifficultySummary summary = DifficultySummary.of("Headline.", List.of());

        DifficultyProfile profile = new DifficultyProfile("difficulty-1", 1L, DifficultyLevel.EASY,
                DifficultyScore.zero(), DifficultyConfidence.zero(), "Explanation.", null, summary,
                java.time.LocalDateTime.now());

        assertThat(profile.supportingFactors()).isEmpty();
    }
}
