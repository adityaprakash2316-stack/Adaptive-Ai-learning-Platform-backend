package com.smart.tutor.difficulty.dto;

import com.smart.tutor.difficulty.DifficultyConfidence;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.difficulty.DifficultyScore;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DifficultyDTOTest {

    private DifficultyDTO build() {
        return new DifficultyDTO("difficulty-1", 1L, DifficultyLevel.MODERATE, 0.5, DifficultyScore.Band.MEDIUM,
                0.6, DifficultyConfidence.Band.MEDIUM, "explanation", List.of("factor-1"), "headline",
                List.of("highlight-1"), LocalDateTime.now());
    }

    @Test
    void constructorDefaultsNullListsToEmpty() {
        DifficultyDTO dto = new DifficultyDTO("difficulty-1", 1L, DifficultyLevel.MODERATE, 0.5,
                DifficultyScore.Band.MEDIUM, 0.6, DifficultyConfidence.Band.MEDIUM, "explanation", null, "headline",
                null, LocalDateTime.now());

        assertThat(dto.supportingFactors()).isEmpty();
        assertThat(dto.highlights()).isEmpty();
    }

    @Test
    void constructorRejectsNullDifficultyId() {
        assertThatThrownBy(() -> new DifficultyDTO(null, 1L, DifficultyLevel.MODERATE, 0.5,
                DifficultyScore.Band.MEDIUM, 0.6, DifficultyConfidence.Band.MEDIUM, "explanation", List.of(),
                "headline", List.of(), LocalDateTime.now())).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullStudentId() {
        assertThatThrownBy(() -> new DifficultyDTO("difficulty-1", null, DifficultyLevel.MODERATE, 0.5,
                DifficultyScore.Band.MEDIUM, 0.6, DifficultyConfidence.Band.MEDIUM, "explanation", List.of(),
                "headline", List.of(), LocalDateTime.now())).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullRecommendedDifficulty() {
        assertThatThrownBy(() -> new DifficultyDTO("difficulty-1", 1L, null, 0.5, DifficultyScore.Band.MEDIUM, 0.6,
                DifficultyConfidence.Band.MEDIUM, "explanation", List.of(), "headline", List.of(),
                LocalDateTime.now())).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullBands() {
        assertThatThrownBy(() -> new DifficultyDTO("difficulty-1", 1L, DifficultyLevel.MODERATE, 0.5, null, 0.6,
                DifficultyConfidence.Band.MEDIUM, "explanation", List.of(), "headline", List.of(),
                LocalDateTime.now())).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new DifficultyDTO("difficulty-1", 1L, DifficultyLevel.MODERATE, 0.5,
                DifficultyScore.Band.MEDIUM, 0.6, null, "explanation", List.of(), "headline", List.of(),
                LocalDateTime.now())).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullExplanationHeadlineOrTimestamp() {
        assertThatThrownBy(() -> new DifficultyDTO("difficulty-1", 1L, DifficultyLevel.MODERATE, 0.5,
                DifficultyScore.Band.MEDIUM, 0.6, DifficultyConfidence.Band.MEDIUM, null, List.of(), "headline",
                List.of(), LocalDateTime.now())).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new DifficultyDTO("difficulty-1", 1L, DifficultyLevel.MODERATE, 0.5,
                DifficultyScore.Band.MEDIUM, 0.6, DifficultyConfidence.Band.MEDIUM, "explanation", List.of(), null,
                List.of(), LocalDateTime.now())).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new DifficultyDTO("difficulty-1", 1L, DifficultyLevel.MODERATE, 0.5,
                DifficultyScore.Band.MEDIUM, 0.6, DifficultyConfidence.Band.MEDIUM, "explanation", List.of(),
                "headline", List.of(), null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void holdsProvidedScalarFields() {
        DifficultyDTO dto = build();

        assertThat(dto.difficultyId()).isEqualTo("difficulty-1");
        assertThat(dto.studentId()).isEqualTo(1L);
        assertThat(dto.recommendedDifficulty()).isEqualTo(DifficultyLevel.MODERATE);
        assertThat(dto.challengeScoreValue()).isEqualTo(0.5);
        assertThat(dto.confidenceValue()).isEqualTo(0.6);
        assertThat(dto.headline()).isEqualTo("headline");
    }
}
