package com.smart.tutor.recommendation;

import com.smart.tutor.recommendation.dto.RecommendationDTO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RecommendationMapperTest {

    private final RecommendationMapper mapper = new RecommendationMapper();

    @Test
    void toDtoCopiesAllResultFields() {
        RecommendationScore score = RecommendationScore.of(0.8);
        RecommendationConfidence confidence = RecommendationConfidence.of(0.8);
        RecommendationSummary summary = RecommendationSummary.of("Headline", List.of("Highlight"));
        RecommendationReason reason = RecommendationReason.of(RecommendationCategory.TOPIC, "code", "description");
        RecommendationResult result = RecommendationResult.of("recommendation-1-100", 1L, List.of(), List.of(),
                List.of(), List.of(), RecommendationResult.Priority.HIGH, score, confidence, List.of(reason),
                summary);

        RecommendationDTO dto = mapper.toDto(result);

        assertThat(dto.recommendationId()).isEqualTo("recommendation-1-100");
        assertThat(dto.studentId()).isEqualTo(1L);
        assertThat(dto.priority()).isEqualTo(RecommendationResult.Priority.HIGH);
        assertThat(dto.scoreValue()).isEqualTo(0.8);
        assertThat(dto.scoreBand()).isEqualTo(RecommendationScore.Band.HIGH);
        assertThat(dto.confidenceValue()).isEqualTo(0.8);
        assertThat(dto.confidenceBand()).isEqualTo(RecommendationConfidence.Band.HIGH);
        assertThat(dto.reasons()).containsExactly(reason);
        assertThat(dto.headline()).isEqualTo("Headline");
        assertThat(dto.highlights()).containsExactly("Highlight");
    }
}
