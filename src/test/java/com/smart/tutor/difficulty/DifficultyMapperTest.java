package com.smart.tutor.difficulty;

import com.smart.tutor.difficulty.dto.DifficultyDTO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DifficultyMapperTest {

    private final DifficultyMapper mapper = new DifficultyMapper();

    private DifficultyProfile profile() {
        DifficultySummary summary = DifficultySummary.of("headline", List.of("highlight-1", "highlight-2"));
        return DifficultyProfile.of("difficulty-1-100", 1L, DifficultyLevel.CHALLENGING, DifficultyScore.of(0.8),
                DifficultyConfidence.of(0.7), "explanation text", List.of("factor-1"), summary);
    }

    @Test
    void toDtoMapsAllProfileFields() {
        DifficultyProfile profile = profile();

        DifficultyDTO dto = mapper.toDto(profile);

        assertThat(dto.difficultyId()).isEqualTo("difficulty-1-100");
        assertThat(dto.studentId()).isEqualTo(1L);
        assertThat(dto.recommendedDifficulty()).isEqualTo(DifficultyLevel.CHALLENGING);
        assertThat(dto.challengeScoreValue()).isEqualTo(0.8);
        assertThat(dto.challengeScoreBand()).isEqualTo(DifficultyScore.Band.HIGH);
        assertThat(dto.confidenceValue()).isEqualTo(0.7);
        assertThat(dto.confidenceBand()).isEqualTo(DifficultyConfidence.Band.MEDIUM);
        assertThat(dto.explanation()).isEqualTo("explanation text");
        assertThat(dto.supportingFactors()).containsExactly("factor-1");
        assertThat(dto.headline()).isEqualTo("headline");
        assertThat(dto.highlights()).containsExactly("highlight-1", "highlight-2");
        assertThat(dto.timestamp()).isEqualTo(profile.timestamp());
    }

    @Test
    void toDtoRejectsNullProfile() {
        assertThatThrownBy(() -> mapper.toDto(null)).isInstanceOf(NullPointerException.class);
    }
}
